package screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import audio.AudioManager;
import engine.Core;
import engine.GameClock;
import engine.GameState;
import entity.Bullet;
import entity.BulletPool;
import entity.Ship;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pause behaviour shared by the campaign and the Infinite screens: the ESC
 * toggle, when it is ignored, and what freezes while the game is paused.
 */
class PauseStateTest {

	private static final Canvas KEY_SOURCE = new Canvas();
	/** Long enough for the wall clock to move noticeably. */
	private static final int WAIT = 60;

	private boolean previousMute;

	@BeforeEach
	void setUp() {
		previousMute = AudioManager.isMuted();
		AudioManager.setMuted(true);
		GameClock.reset();
		setKey(KeyEvent.VK_ESCAPE, false);
		setKey(KeyEvent.VK_SPACE, false);
	}

	@AfterEach
	void cleanUp() {
		setKey(KeyEvent.VK_ESCAPE, false);
		setKey(KeyEvent.VK_SPACE, false);
		GameClock.reset();
		AudioManager.setMuted(previousMute);
	}

	@Test
	void campaignEscapePausesThenResumes() {
		assertEscapeToggles(campaignScreen());
	}

	@Test
	void infiniteEscapePausesThenResumes() {
		assertEscapeToggles(infiniteScreen());
	}

	@Test
	void campaignHoldingEscapeTogglesOnlyOnce() {
		assertHoldingEscapeTogglesOnce(campaignScreen());
	}

	@Test
	void infiniteHoldingEscapeTogglesOnlyOnce() {
		assertHoldingEscapeTogglesOnce(infiniteScreen());
	}

	@Test
	void campaignEscapeIsIgnoredDuringTheInputDelay() {
		GameScreen screen = campaignScreen();
		screen.inputDelay = Core.getCooldown(60_000);
		screen.inputDelay.reset();

		pressEscapeOnce(screen);

		assertFalse(screen.isPaused());
	}

	@Test
	void infiniteEscapeIsIgnoredDuringTheInputDelay() {
		InfiniteGameScreen screen = infiniteScreen();
		screen.inputDelay = Core.getCooldown(60_000);
		screen.inputDelay.reset();

		pressEscapeOnce(screen);

		assertFalse(screen.isPaused());
	}

	@Test
	void campaignEscapeIsIgnoredOnceTheLevelIsFinished() throws Exception {
		GameScreen screen = campaignScreen();
		screen.inputDelay = Core.getCooldown(0);
		setField(screen, "levelFinished", true);

		pressEscapeOnce(screen);

		assertFalse(screen.isPaused());
	}

	@Test
	void infiniteEscapeIsIgnoredOnceTheGameIsOver() throws Exception {
		InfiniteGameScreen screen = infiniteScreen();
		screen.inputDelay = Core.getCooldown(0);
		setField(screen, "gameOver", true);

		pressEscapeOnce(screen);

		assertFalse(screen.isPaused());
	}

	@Test
	void campaignPauseFreezesTheGameClockUntilResume()
			throws InterruptedException {
		assertClockFreezesWhilePaused(campaignScreen());
	}

	@Test
	void infinitePauseFreezesTheGameClockUntilResume()
			throws InterruptedException {
		assertClockFreezesWhilePaused(infiniteScreen());
	}

	@Test
	void infinitePauseFreezesTheEnemyBullets() throws Exception {
		InfiniteGameScreen screen = infiniteScreen();
		screen.inputDelay = Core.getCooldown(0);
		Bullet bullet = addEnemyBulletAtShip(screen);
		pressEscapeOnce(screen);
		assertTrue(screen.isPaused());
		int y = bullet.getPositionY();

		for (int i = 0; i < 5; i++)
			screen.update();

		assertEquals(y, bullet.getPositionY());
	}

	@Test
	void campaignResumeOptionLeavesThePause() {
		assertResumeOptionLeavesPause(campaignScreen());
	}

	@Test
	void infiniteResumeOptionLeavesThePause() {
		assertResumeOptionLeavesPause(infiniteScreen());
	}

	private void assertEscapeToggles(final Screen screen) {
		screen.inputDelay = Core.getCooldown(0);

		pressEscapeOnce(screen);
		assertTrue(screen.isPaused());

		pressEscapeOnce(screen);
		assertFalse(screen.isPaused());
	}

	private void assertHoldingEscapeTogglesOnce(final Screen screen) {
		screen.inputDelay = Core.getCooldown(0);

		setKey(KeyEvent.VK_ESCAPE, true);
		for (int i = 0; i < 4; i++)
			screen.update();
		setKey(KeyEvent.VK_ESCAPE, false);

		assertTrue(screen.isPaused());
	}

	private void assertClockFreezesWhilePaused(final Screen screen)
			throws InterruptedException {
		screen.inputDelay = Core.getCooldown(0);

		pressEscapeOnce(screen);
		long frozen = GameClock.now();
		Thread.sleep(WAIT);
		screen.update();
		assertEquals(frozen, GameClock.now());

		pressEscapeOnce(screen);
		assertFalse(screen.isPaused());
		long resumed = GameClock.now();
		Thread.sleep(WAIT);
		assertTrue(GameClock.now() > resumed);
	}

	/** Resume is the first menu option, so Space on it leaves the pause. */
	private void assertResumeOptionLeavesPause(final Screen screen) {
		screen.inputDelay = Core.getCooldown(0);
		pressEscapeOnce(screen);
		assertTrue(screen.isPaused());
		assertEquals(0, screen.getSelectedPauseOption());

		setKey(KeyEvent.VK_SPACE, true);
		screen.update();
		setKey(KeyEvent.VK_SPACE, false);

		assertFalse(screen.isPaused());
	}

	private GameScreen campaignScreen() {
		GameScreen screen = new GameScreen(
				new GameState(1, 0, 3, 0, 0),
				new engine.GameSettings(5, 4, 60, 2000),
				false, 448, 520, 60);
		screen.initialize();
		return screen;
	}

	private InfiniteGameScreen infiniteScreen() {
		InfiniteGameScreen screen = new InfiniteGameScreen(
				new GameState(1, 0, 3, 0, 0), 448, 520, 60);
		screen.initialize();
		return screen;
	}

	/** Presses ESC for one frame, then releases it. */
	private void pressEscapeOnce(final Screen screen) {
		setKey(KeyEvent.VK_ESCAPE, true);
		try {
			screen.update();
		} finally {
			setKey(KeyEvent.VK_ESCAPE, false);
		}
		// One frame with ESC up, so the next press counts as a new one.
		screen.update();
	}

	@SuppressWarnings("unchecked")
	private Bullet addEnemyBulletAtShip(final InfiniteGameScreen screen)
			throws Exception {
		Ship ship = (Ship) field(screen, "ship");
		Set<Bullet> bullets = (Set<Bullet>) field(screen, "enemyBullets");
		Bullet bullet = BulletPool.getBullet(
				ship.getPositionX() + ship.getWidth() / 2,
				ship.getPositionY() - 100, 5, Bullet.Owner.ENEMY);
		bullets.add(bullet);
		return bullet;
	}

	private Object field(final Screen screen, final String name)
			throws Exception {
		Field field = screen.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field.get(screen);
	}

	private void setField(final Screen screen, final String name,
			final Object value) throws Exception {
		Field field = screen.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(screen, value);
	}

	private void setKey(final int keyCode, final boolean pressed) {
		KeyEvent event = new KeyEvent(KEY_SOURCE,
				pressed ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
				System.currentTimeMillis(), 0, keyCode,
				KeyEvent.CHAR_UNDEFINED);
		if (pressed) {
			Core.getInputManager().keyPressed(event);
		} else {
			Core.getInputManager().keyReleased(event);
		}
	}
}
