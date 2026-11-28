package ru.yanii.tools;

import org.microemu.android.asm.AndroidProducer;
import org.microemu.android.asm.MethodRenamer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;

public final class JarInstrumenter {
    private JarInstrumenter() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "Usage: JarInstrumenter <input.jar> <output-classes.jar> <resource-directory>");
        }
        File input = new File(args[0]);
        File output = new File(args[1]);
        File resourceDir = new File(args[2]);
        if (!input.isFile()) {
            throw new IOException("Input JAR not found: " + input.getAbsolutePath());
        }
        File parent = output.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Cannot create output directory: " + parent);
        }
        if (!resourceDir.isDirectory() && !resourceDir.mkdirs()) {
            throw new IOException("Cannot create resource directory: " + resourceDir);
        }

        Path resourceRoot = resourceDir.toPath().toAbsolutePath().normalize();
        Path midletManifest = resourceRoot.resolve("MIDLET-META-INF/MANIFEST.MF");
        clearGeneratedResources(resourceRoot, midletManifest);

        try (JarFile jar = new JarFile(input)) {
            List<JarEntry> entries = new ArrayList<>();
            MethodRenamer.Builder renamerBuilder = new MethodRenamer.Builder();
            int classCount = 0;
            int resourceCount = 0;
            Enumeration<JarEntry> enumeration = jar.entries();
            while (enumeration.hasMoreElements()) {
                JarEntry entry = enumeration.nextElement();
                entries.add(entry);
                if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                    byte[] bytes;
                    try (var in = jar.getInputStream(entry)) {
                        bytes = in.readAllBytes();
                    }
                    renamerBuilder.addClass(bytes);
                    classCount++;
                }
            }
            MethodRenamer renamer = renamerBuilder.build();

            try (JarOutputStream out = new JarOutputStream(new FileOutputStream(output))) {
                for (JarEntry entry : entries) {
                    if (entry.isDirectory() || !entry.getName().endsWith(".class")) continue;
                    JarEntry target = new JarEntry(entry.getName());
                    if (entry.getTime() >= 0) target.setTime(entry.getTime());
                    out.putNextEntry(target);
                    byte[] bytes;
                    try (var in = jar.getInputStream(entry)) {
                        bytes = in.readAllBytes();
                    }
                    out.write(AndroidProducer.instrument(bytes, entry.getName(), renamer));
                    out.closeEntry();
                }
            }

            for (JarEntry entry : entries) {
                String name = entry.getName();
                if (entry.isDirectory() || name.endsWith(".class") || name.startsWith("META-INF/")) continue;
                Path target = resourceRoot.resolve(name).normalize();
                if (!target.startsWith(resourceRoot)) {
                    throw new IOException("Unsafe resource path in JAR: " + name);
                }
                Files.createDirectories(target.getParent());
                try (var in = jar.getInputStream(entry)) {
                    Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                resourceCount++;
            }
            System.out.println("Instrumented classes: " + classCount);
            System.out.println("Extracted game resources: " + resourceCount);
            System.out.println("Class JAR: " + output.getAbsolutePath());
            System.out.println("Resource root: " + resourceDir.getAbsolutePath());
        }
    }

    private static void clearGeneratedResources(Path root, Path keep) throws IOException {
        if (!Files.exists(root)) return;
        try (var paths = Files.walk(root)) {
            paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                if (path.equals(root) || path.equals(keep) || keep.startsWith(path)) return;
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            });
        } catch (java.io.UncheckedIOException e) {
            throw e.getCause();
        }
    }
}
