package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.GameClock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The shield is measured on the game clock, so a pause must not drain it. */
class PlayerStatusPauseTest {

	/** Long enough for the wall clock to move noticeably. */
	private static final int WAIT = 120;
	/** Allowed drift on the remaining shield time, in milliseconds. */
	private static final int TOLERANCE = 60;

	@BeforeEach
	void startFresh() {
		GameClock.reset();
	}

	@AfterEach
	void leaveRunning() {
		GameClock.reset();
	}

	@Test
	void statusClockIsFrozenWhilePaused() throws InterruptedException {
		PlayerStatus status = new PlayerStatus(3, 3, true);
		GameClock.pause();
		long frozen = status.currentTimeMillis();

		Thread.sleep(WAIT);

		assertEquals(frozen, status.currentTimeMillis());
	}

	@Test
	void shieldKeepsItsRemainingTimeAcrossAPause()
			throws InterruptedException {
		PlayerStatus status = new PlayerStatus(3, 3, true);
		assertTrue(status.activateShield());
		int before = status.getShieldRemainingMillis();

		GameClock.pause();
		Thread.sleep(WAIT);
		GameClock.resume();

		int after = status.getShieldRemainingMillis();
		assertTrue(status.isShieldActive());
		assertTrue(Math.abs(before - after) < TOLERANCE,
				"shield drained during the pause: " + before + " -> " + after);
	}
}
