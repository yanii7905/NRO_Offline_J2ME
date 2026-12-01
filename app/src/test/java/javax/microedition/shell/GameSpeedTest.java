package javax.microedition.shell;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Test;

public class GameSpeedTest {
	@After
	public void resetSpeed() {
		GameSpeed.setMultiplierQuarterUnits(4);
	}

	@Test
	public void scalesFrameDelaysInQuarterSpeedSteps() {
		assertEquals(100, GameSpeed.scaleDelay(100));

		GameSpeed.setMultiplierQuarterUnits(5);
		assertEquals(80, GameSpeed.scaleDelay(100));

		GameSpeed.setMultiplierQuarterUnits(6);
		assertEquals(67, GameSpeed.scaleDelay(100));

		GameSpeed.setMultiplierQuarterUnits(12);
		assertEquals(34, GameSpeed.scaleDelay(100));

		GameSpeed.setMultiplierQuarterUnits(20);
		assertEquals(20, GameSpeed.scaleDelay(100));
	}

	@Test
	public void acceptsOnlySpeedsFromOneToFiveTimes() {
		GameSpeed.setMultiplierQuarterUnits(20);
		assertEquals(20, GameSpeed.getMultiplierQuarterUnits());
		GameSpeed.setMultiplierQuarterUnits(4);

		for (int speed : new int[]{3, 21}) {
			try {
				GameSpeed.setMultiplierQuarterUnits(speed);
				fail("Expected IllegalArgumentException for speed " + speed);
			} catch (IllegalArgumentException expected) {
				assertEquals(4, GameSpeed.getMultiplierQuarterUnits());
			}
		}
	}
}
