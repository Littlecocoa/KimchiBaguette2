package entity.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.GameClock;
import entity.Ship;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Buffs and the Orbital Annihilator are measured on the game clock, so a
 * pause must not make them progress.
 */
class PauseTimersTest {

	/** Longer than the test buff, so a wall-clock timer would expire. */
	private static final int WAIT = 200;
	/** Duration of the test buff, in milliseconds. */
	private static final long BUFF_DURATION = 100;

	/** Buff that only counts how many times it was removed. */
	private static final class CountingBuff extends Item {
		private int removed = 0;

		CountingBuff() {
			super(0, 0, 1, 1, null);
		}

		@Override
		public void applyEffect(final Ship ship) {
		}

		@Override
		public void removeEffect(final Ship ship) {
			this.removed++;
		}

		@Override
		public long getDuration() {
			return BUFF_DURATION;
		}

		@Override
		public String getName() {
			return "Counting";
		}
	}

	@BeforeEach
	void startFresh() {
		GameClock.reset();
	}

	@AfterEach
	void leaveRunning() {
		GameClock.reset();
	}

	@Test
	void buffDoesNotExpireWhilePaused() throws InterruptedException {
		BuffManager buffs = new BuffManager();
		Ship ship = new Ship(100, 100);
		CountingBuff buff = new CountingBuff();
		buffs.addBuff(buff, ship);

		GameClock.pause();
		Thread.sleep(WAIT);
		GameClock.resume();
		buffs.update(ship);

		assertEquals(0, buff.removed, "the buff expired during the pause");
		assertTrue(buffs.getActiveBuffsRemainingTime().containsKey("Counting"));
	}

	@Test
	void buffStillExpiresAfterResume() throws InterruptedException {
		BuffManager buffs = new BuffManager();
		Ship ship = new Ship(100, 100);
		CountingBuff buff = new CountingBuff();
		buffs.addBuff(buff, ship);

		Thread.sleep(WAIT);
		buffs.update(ship);

		assertEquals(1, buff.removed);
	}

	@Test
	void annihilatorChargeIsFrozenWhilePaused() throws InterruptedException {
		OrbitalAnnihilator annihilator = new OrbitalAnnihilator();
		annihilator.arm();
		assertTrue(annihilator.trigger());

		GameClock.pause();
		float before = annihilator.getChargeProgress();
		Thread.sleep(WAIT);
		float after = annihilator.getChargeProgress();
		GameClock.resume();

		assertEquals(before, after, "the charge progressed during the pause");
		assertTrue(annihilator.isCharging());
	}
}
