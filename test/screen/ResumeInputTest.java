package screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import audio.AudioManager;
import engine.Core;
import engine.GameClock;
import engine.GameSettings;
import engine.GameState;
import entity.Bullet;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import records.Achievement;
import records.RecordsService;

/**
 * KAN-44: resuming from the pause menu must not give the player a free
 * frame of input, and the achievement notice (Records) must follow the
 * game clock instead of the wall clock.
 */
class ResumeInputTest {
	private static final Canvas KEY_SOURCE = new Canvas();

	private boolean previousMute;

	@BeforeEach
	void setUp() {
		previousMute = AudioManager.isMuted();
		AudioManager.setMuted(true);
		releaseAllKeys();
		GameClock.reset();
	}

	@AfterEach
	void cleanUp() throws Exception {
		releaseAllKeys();
		GameClock.resume();
		setRecordsService(null);
		AudioManager.setMuted(previousMute);
	}

	@Test
	void campaignResumeWithSpaceDoesNotFire() throws Exception {
		resumeWithSpaceDoesNotFire(campaignScreen());
	}

	@Test
	void infiniteResumeWithSpaceDoesNotFire() throws Exception {
		resumeWithSpaceDoesNotFire(infiniteScreen());
	}

	@Test
	void campaignResumeWithEscapeKeepsHeldFire() throws Exception {
		resumeWithEscapeKeepsHeldFire(campaignScreen());
	}

	@Test
	void infiniteResumeWithEscapeKeepsHeldFire() throws Exception {
		resumeWithEscapeKeepsHeldFire(infiniteScreen());
	}

	@Test
	void campaignAchievementNoticeSurvivesPause() throws Exception {
		achievementNoticeSurvivesPause(true);
	}

	@Test
	void infiniteAchievementNoticeSurvivesPause() throws Exception {
		achievementNoticeSurvivesPause(false);
	}

	/**
	 * Picking "Resume" with SPACE must not shoot, even though SPACE is still
	 * held on the next frames. A new press shoots normally.
	 */
	private void resumeWithSpaceDoesNotFire(final Screen screen)
			throws Exception {
		String name = screen.getClass().getSimpleName();
		pressEscape(screen);
		assertTrue(screen.isPaused(), name + " should be paused");

		// "Resume" is the first option, SPACE confirms it.
		setKey(KeyEvent.VK_SPACE, true);
		screen.update();
		assertFalse(screen.isPaused(), name + " should have resumed");

		screen.update();
		screen.update();
		assertEquals(0, bullets(screen).size(),
				name + ": the SPACE that picked Resume must not shoot");

		setKey(KeyEvent.VK_SPACE, false);
		screen.update();
		setKey(KeyEvent.VK_SPACE, true);
		screen.update();
		assertTrue(bullets(screen).size() > 0,
				name + ": a new SPACE press must shoot again");
	}

	/**
	 * Resuming with ESC is not a menu choice: a player who keeps SPACE held
	 * through the pause goes on shooting right away.
	 */
	private void resumeWithEscapeKeepsHeldFire(final Screen screen)
			throws Exception {
		String name = screen.getClass().getSimpleName();
		pressEscape(screen);
		assertTrue(screen.isPaused(), name + " should be paused");

		setKey(KeyEvent.VK_SPACE, true);
		// The SPACE press confirms "Resume" while paused, so set the menu's
		// previous SPACE state first: here SPACE was held before the pause.
		setField(Screen.class, screen, "pauseSpaceWasDown", true);
		pressEscape(screen);
		assertFalse(screen.isPaused(), name + " should have resumed");

		screen.update();
		assertTrue(bullets(screen).size() > 0,
				name + ": held fire continues after an ESC resume");
	}

	/**
	 * A notice shown before a pause must still be shown after it, because its
	 * 3 seconds are counted on the game clock.
	 */
	private void achievementNoticeSurvivesPause(final boolean campaign)
			throws Exception {
		Path dir = Files.createTempDirectory("kan44-records");
		RecordsService records = new RecordsService(
				dir.resolve("records.properties"));
		setRecordsService(records);
		try {
			Screen screen = campaign ? campaignScreen() : infiniteScreen();
			Achievement shown = Achievement.values()[0];
			setField(screen.getClass(), screen, "visibleAchievement", shown);
			setField(screen.getClass(), screen, "achievementNoticeUntil",
					GameClock.now() + 100);

			pressEscape(screen);
			assertTrue(screen.isPaused());
			Thread.sleep(250);
			pressEscape(screen);
			assertFalse(screen.isPaused());
			screen.update();

			assertNotNull(getField(screen, "visibleAchievement"),
					"the notice must not run out while paused");
		} finally {
			setRecordsService(null);
			records.close();
		}
	}

	private GameScreen campaignScreen() {
		GameScreen screen = new GameScreen(new GameState(1, 0, 3, 0, 0),
				new GameSettings(5, 4, 60, 2000), false, 448, 520, 60);
		screen.initialize();
		screen.inputDelay = Core.getMenuCooldown(0);
		return screen;
	}

	private InfiniteGameScreen infiniteScreen() {
		InfiniteGameScreen screen = new InfiniteGameScreen(
				new GameState(1, 0, 3, 0, 0), 448, 520, 60);
		screen.initialize();
		screen.inputDelay = Core.getMenuCooldown(0);
		return screen;
	}

	/** Presses and releases ESC, one frame each. */
	private void pressEscape(final Screen screen) {
		setKey(KeyEvent.VK_ESCAPE, true);
		screen.update();
		setKey(KeyEvent.VK_ESCAPE, false);
		screen.update();
	}

	@SuppressWarnings("unchecked")
	private Set<Bullet> bullets(final Screen screen) throws Exception {
		return (Set<Bullet>) getField(screen, "bullets");
	}

	private void releaseAllKeys() {
		setKey(KeyEvent.VK_ESCAPE, false);
		setKey(KeyEvent.VK_SPACE, false);
	}

	private void setKey(final int code, final boolean pressed) {
		KeyEvent event = new KeyEvent(KEY_SOURCE,
				pressed ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
				System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED);
		if (pressed) {
			Core.getInputManager().keyPressed(event);
		} else {
			Core.getInputManager().keyReleased(event);
		}
	}

	private Object getField(final Screen screen, final String name)
			throws Exception {
		Field field = screen.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field.get(screen);
	}

	private void setField(final Class<?> type, final Object target,
						  final String name, final Object value) throws Exception {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private void setRecordsService(final RecordsService records)
			throws Exception {
		Field field = Core.class.getDeclaredField("recordsService");
		field.setAccessible(true);
		field.set(null, records);
	}
}
