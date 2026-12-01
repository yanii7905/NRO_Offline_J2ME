package javax.microedition.shell;

public final class GameSpeed {
	private static volatile ClockState clock = new ClockState(
			System.nanoTime(), System.currentTimeMillis(), 4);

	private GameSpeed() {}

	public static int getMultiplierQuarterUnits() {
		return clock.multiplierQuarterUnits;
	}

	public static synchronized void setMultiplierQuarterUnits(int multiplierQuarterUnits) {
		if (multiplierQuarterUnits < 4 || multiplierQuarterUnits > 20) {
			throw new IllegalArgumentException("Game speed must be between 1x and 5x in 0.25x steps");
		}
		long nowNanos = System.nanoTime();
		long virtualNow = currentTimeMillis();
		clock = new ClockState(nowNanos, virtualNow, multiplierQuarterUnits);
	}

	public static long currentTimeMillis() {
		ClockState current = clock;
		long elapsedMillis = (System.nanoTime() - current.baseRealNanos) / 1_000_000L;
		long scaledElapsed = (elapsedMillis / 4) * current.multiplierQuarterUnits
				+ ((elapsedMillis % 4) * current.multiplierQuarterUnits) / 4;
		return current.baseVirtualMillis + scaledElapsed;
	}

	public static long scaleDelay(long millis) {
		if (millis <= 0) {
			return millis;
		}
		int speed = clock.multiplierQuarterUnits;
		long scaled = (millis / speed) * 4;
		long remainder = (millis % speed) * 4;
		return scaled + remainder / speed + (remainder % speed == 0 ? 0 : 1);
	}

	public static void sleep(long millis) throws InterruptedException {
		Thread.sleep(scaleDelay(millis));
	}

	public static void sleep(long millis, int nanos) throws InterruptedException {
		if (millis < 0 || nanos < 0 || nanos > 999999) {
			Thread.sleep(millis, nanos);
			return;
		}
		int speed = clock.multiplierQuarterUnits;
		if (speed == 4) {
			Thread.sleep(millis, nanos);
			return;
		}
		long scaledMillis = (millis / speed) * 4;
		long remainderNanos = (millis % speed) * 1_000_000L + nanos;
		long scaledRemainderNanos = (remainderNanos / speed) * 4;
		long fractionalNanos = (remainderNanos % speed) * 4;
		scaledRemainderNanos += fractionalNanos / speed;
		if (fractionalNanos % speed != 0) {
			scaledRemainderNanos++;
		}
		scaledMillis += scaledRemainderNanos / 1_000_000L;
		Thread.sleep(scaledMillis, (int) (scaledRemainderNanos % 1_000_000L));
	}

	private static final class ClockState {
		final long baseRealNanos;
		final long baseVirtualMillis;
		final int multiplierQuarterUnits;

		ClockState(long baseRealNanos, long baseVirtualMillis, int multiplierQuarterUnits) {
			this.baseRealNanos = baseRealNanos;
			this.baseVirtualMillis = baseVirtualMillis;
			this.multiplierQuarterUnits = multiplierQuarterUnits;
		}
	}
}
