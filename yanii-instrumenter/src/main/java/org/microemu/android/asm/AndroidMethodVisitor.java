package org.microemu.android.asm;

import static org.objectweb.asm.Opcodes.*;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import java.util.ArrayList;

public class AndroidMethodVisitor extends MethodVisitor {
	static boolean USE_PANIC_LOGGING = false;
	private final ArrayList<Label> exceptionHandlers = new ArrayList<>();
	private final boolean returnsBoolean;
	private final MethodRenamer renamer;
	private final String className;

	public AndroidMethodVisitor(MethodVisitor methodVisitor) {
		this(methodVisitor, false, null, null);
	}

	AndroidMethodVisitor(MethodVisitor methodVisitor, boolean returnsBoolean) {
		this(methodVisitor, returnsBoolean, null, null);
	}

	AndroidMethodVisitor(MethodVisitor methodVisitor, boolean returnsBoolean, MethodRenamer renamer) {
		this(methodVisitor, returnsBoolean, renamer, null);
	}

	AndroidMethodVisitor(MethodVisitor methodVisitor, boolean returnsBoolean, MethodRenamer renamer,
						 String className) {
		super(ASM9, methodVisitor);
		this.returnsBoolean = returnsBoolean;
		this.renamer = renamer;
		this.className = className;
	}

	@Override
	public void visitLabel(Label label) {
		mv.visitLabel(label);
		if (USE_PANIC_LOGGING && exceptionHandlers.contains(label)) {
			mv.visitInsn(DUP);
			mv.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Throwable", "printStackTrace", "()V", false);
		}
	}

	@Override
	public void visitInsn(int opcode) {
		if (opcode == IRETURN && returnsBoolean) {
			super.visitInsn(ICONST_1);
			super.visitInsn(IAND);
		}
		super.visitInsn(opcode);
	}

	@Override
	public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
		if (renamer != null) {
			String renamed = renamer.getRenamedMethod(owner, name, desc);
			if (renamed != null) {
				name = renamed;
			}
		}
		switch (owner) {
			case "java/lang/Class":
				if (name.equals("getResourceAsStream")) {
					mv.visitMethodInsn(INVOKESTATIC, "javax/microedition/util/ContextHolder",
							name, "(Ljava/lang/Class;Ljava/lang/String;)Ljava/io/InputStream;", itf);
					return;
				}
				break;
			case "java/lang/Thread":
				if (name.equals("yield")) {
					mv.visitLdcInsn(1L);
					mv.visitMethodInsn(opcode, owner, "sleep", "(J)V", false);
					return;
				} else if (opcode == INVOKESTATIC && name.equals("sleep")
						&& "x/xgta".equals(className)) {
					mv.visitMethodInsn(opcode, "javax/microedition/shell/GameSpeed", name, desc, false);
					return;
				}
				break;
			case "java/lang/String":
				if (name.equals("<init>") && desc.startsWith("([B") && !desc.endsWith("Ljava/lang/String;)V")) {
					injectGetPropertyEncoding();
					String descriptor = new StringBuilder(desc.length() + 18)
							.append(desc)
							.insert(desc.length() - 2, "Ljava/lang/String;")
							.toString();
					mv.visitMethodInsn(opcode, owner, name, descriptor, itf);
					return;
				} else if (name.equals("getBytes"))
					if (desc.equals("()[B")) {
						injectGetPropertyEncoding();
						mv.visitMethodInsn(opcode, owner, name, "(Ljava/lang/String;)[B", itf);
						return;
					}
				break;
			case "java/io/InputStreamReader":
				if (name.equals("<init>") && desc.equals("(Ljava/io/InputStream;)V")) {
					injectGetPropertyEncoding();
					mv.visitMethodInsn(opcode, owner, name, "(Ljava/io/InputStream;Ljava/lang/String;)V", itf);
					return;
				}
				break;
			case "java/io/OutputStreamWriter":
				if (name.equals("<init>") && desc.equals("(Ljava/io/OutputStream;)V")) {
					injectGetPropertyEncoding();
					mv.visitMethodInsn(opcode, owner, name, "(Ljava/io/OutputStream;Ljava/lang/String;)V", itf);
					return;
				}
				break;
			case "java/io/ByteArrayOutputStream":
				if (name.equals("toString") && desc.equals("()Ljava/lang/String;")) {
					injectGetPropertyEncoding();
					mv.visitMethodInsn(opcode, owner, name, "(Ljava/lang/String;)Ljava/lang/String;", itf);
					return;
				}
				break;
			case "java/io/PrintStream":
				if (name.equals("<init>") && desc.equals("(Ljava/io/OutputStream;)V")) {
					mv.visitInsn(ICONST_0);
					injectGetPropertyEncoding();
					mv.visitMethodInsn(opcode, owner, name, "(Ljava/io/OutputStream;ZLjava/lang/String;)V", itf);
					return;
				}
				break;
			case "com/siemens/mp/io/Connection":
				if (opcode == INVOKESTATIC && name.equals("setListener")) {
					name = "setListenerCompat";
				}
				break;
			case "java/lang/System":
				if (opcode == INVOKESTATIC && name.equals("currentTimeMillis")
						&& "x/xgta".equals(className)) {
					mv.visitMethodInsn(opcode, "javax/microedition/shell/GameSpeed", name, desc, false);
					return;
				}
				if (opcode == INVOKESTATIC && name.equals("getProperty")) {
					mv.visitMethodInsn(opcode, "javax/microedition/shell/MidletSystem", name, desc, itf);
					return;
				}
				break;
			case "x/xm93":
				if (opcode == INVOKESTATIC && name.equals("x3u4") && desc.equals("()V")) {
					return;
				}
				break;
			case "java/util/Timer":
				owner = "javax/microedition/shell/custom/Timer";
				break;
			case "java/util/TimerTask":
				owner = "javax/microedition/shell/custom/TimerTask";
				break;
		}
		desc = desc.replace("java/util/Timer", "javax/microedition/shell/custom/Timer");
		mv.visitMethodInsn(opcode, owner, name, desc, itf);
	}

	private void injectGetPropertyEncoding() {
		mv.visitLdcInsn("microedition.encoding");
		mv.visitMethodInsn(INVOKESTATIC, "java/lang/System", "getProperty",
				"(Ljava/lang/String;)Ljava/lang/String;", false);
	}

	@Override
	public void visitTryCatchBlock(final Label start, final Label end, final Label handler, final String type) {
		if (USE_PANIC_LOGGING && type != null) {
			exceptionHandlers.add(handler);
		}
		mv.visitTryCatchBlock(start, end, handler, type);
	}

	@Override
	public void visitTypeInsn(int opcode, String type) {
		type = type.replace("java/util/Timer", "javax/microedition/shell/custom/Timer");
		super.visitTypeInsn(opcode, type);
	}

	@Override
	public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
		descriptor = descriptor.replace("java/util/Timer", "javax/microedition/shell/custom/Timer");
		owner = owner.replace("java/util/Timer", "javax/microedition/shell/custom/Timer");
		super.visitFieldInsn(opcode, owner, name, descriptor);
	}

	@Override
	public void visitMultiANewArrayInsn(String descriptor, int numDimensions) {
		descriptor = descriptor.replace("java/util/Timer", "javax/microedition/shell/custom/Timer");
		super.visitMultiANewArrayInsn(descriptor, numDimensions);
	}
}
