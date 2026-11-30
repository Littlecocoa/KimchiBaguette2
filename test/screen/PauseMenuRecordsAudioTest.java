package screen;

import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import audio.AudioBus;
import audio.AudioManager;
import engine.Core;
import engine.GameClock;
import engine.GameSettings;
import engine.GameState;
import records.RecordsService;
import records.RunSession;

/**
 * KAN-52: regression checks for the pause menu, its effect on records and
 * its effect on the background music, in both game screens.
 *
 * Standalone main() test, run in its own JVM because the screens share static
 * state (GameClock, AudioManager, Core). Registered in smokeTestClasses.
 */
public final class PauseMenuRecordsAudioTest {

	private static final Canvas KEY_SOURCE = new Canvas();

	/** Pause menu options, in the order DrawManager shows them. */
	private static final int RESUME = 0;
	private static final int SETTINGS = 1;
	private static final int ABANDON = 2;

	/** A little longer than Screen.PAUSE_SELECTION_TIME (200 ms). */
	private static final long MENU_WAIT = 260;

	private static int checks;

	private PauseMenuRecordsAudioTest() {
	}

	public static void main(final String[] args) throws Exception {
		Path dir = Files.createTempDirectory("kan52-records");
		RecordsService records = new RecordsService(dir.resolve("records.properties"));
		setRecordsService(records);
		try {
			// Pause menu, campaign and infinite mode.
			escTogglesPauseOnce(campaign(null));
			escTogglesPauseOnce(infinite(null));
			escIgnoredDuringInputDelay();
			escIgnoredAfterGameOver();
			menuNavigationWraps(infinite(null));
			resumeOptionResumes(campaign(null));
			abandonAsksForConfirmation(campaign(null));
			abandonAsksForConfirmation(infinite(null));
			escCancelsAbandonConfirmation(infinite(null));

			// Records.
			abandonClosesTheRecordedRun(records);
			resumeDoesNotAbandonTheRun(records);
			pausedTimeIsNotPlayTime(records);

			// Audio and clock.
			pauseFreezesBgmAndClock(campaign(null));
			pauseFreezesBgmAndClock(infinite(null));
			abandonLeavesBgmAndClockRunning(records);
		} finally {
			setRecordsService(null);
			records.close();
		}
		System.out.println("PauseMenuRecordsAudioTest passed: " + checks + " checks.");
	}

	// ------------------------------------------------------------ Pause menu

	/** ESC pauses, holding it does not toggle again, a new press resumes. */
	private static void escTogglesPauseOnce(final Screen screen) {
		String name = screen.getClass().getSimpleName();
		keyDown(screen, KeyEvent.VK_ESCAPE);
		update(screen);
		check(screen.isPaused(), name + ": ESC pauses");
		update(screen);
		update(screen);
		check(screen.isPaused(), name + ": holding ESC toggles only once");
		keyUp(screen, KeyEvent.VK_ESCAPE);
		update(screen);
		tap(screen, KeyEvent.VK_ESCAPE);
		check(!screen.isPaused(), name + ": a second ESC resumes");
	}

	/** ESC does nothing before the input delay is over. */
	private static void escIgnoredDuringInputDelay() {
		GameScreen screen = campaign(null);
		screen.inputDelay = Core.getMenuCooldown(60_000);
		screen.inputDelay.reset();
		tap(screen, KeyEvent.VK_ESCAPE);
		check(!screen.isPaused(), "ESC is ignored during the input delay");
	}

	/** Pausing once the game is over does nothing. */
	private static void escIgnoredAfterGameOver() throws Exception {
		GameScreen campaign = campaign(null);
		setField(GameScreen.class, campaign, "levelFinished", true);
		tap(campaign, KeyEvent.VK_ESCAPE);
		check(!campaign.isPaused(), "GameScreen: ESC is ignored once the level is over");

		InfiniteGameScreen infinite = infinite(null);
		setField(InfiniteGameScreen.class, infinite, "gameOver", true);
		tap(infinite, KeyEvent.VK_ESCAPE);
		check(!infinite.isPaused(), "InfiniteGameScreen: ESC is ignored after game over");
	}

	/** Up and down move through the three options and wrap around. */
	private static void menuNavigationWraps(final Screen screen) throws Exception {
		pause(screen);
		check(screen.getSelectedPauseOption() == RESUME, "The menu opens on Resume");
		menuMove(screen, KeyEvent.VK_DOWN);
		check(screen.getSelectedPauseOption() == SETTINGS, "Down selects Settings");
		menuMove(screen, KeyEvent.VK_DOWN);
		check(screen.getSelectedPauseOption() == ABANDON, "Down selects Abandon run");
		menuMove(screen, KeyEvent.VK_DOWN);
		check(screen.getSelectedPauseOption() == RESUME, "Down wraps to Resume");
		menuMove(screen, KeyEvent.VK_UP);
		check(screen.getSelectedPauseOption() == ABANDON, "Up wraps to Abandon run");
		check(screen.isPaused(), "Moving in the menu keeps the game paused");

		// Reopening the menu starts again on Resume.
		tap(screen, KeyEvent.VK_ESCAPE);
		pause(screen);
		check(screen.getSelectedPauseOption() == RESUME, "Reopening the menu selects Resume");
	}

	/** Space on Resume returns to play. */
	private static void resumeOptionResumes(final GameScreen screen) {
		pause(screen);
		tap(screen, KeyEvent.VK_SPACE);
		check(!screen.isPaused(), "Resume returns to play");
		check(!screen.isAbandoned(), "Resume does not abandon the stage");
	}

	/** Abandon run asks first, with No selected; No keeps the game paused. */
	private static void abandonAsksForConfirmation(final Screen screen) throws Exception {
		String name = screen.getClass().getSimpleName();
		openAbandon(screen);
		check(screen.isConfirmingAbandon(), name + ": Abandon run asks for confirmation");
		check(screen.getSelectedAbandonOption() == Screen.ABANDON_NO,
				name + ": the confirmation opens on No");
		check(screen.isRunning, name + ": asking does not leave the screen");

		tap(screen, KeyEvent.VK_SPACE);
		check(!screen.isConfirmingAbandon(), name + ": No closes the confirmation");
		check(screen.isPaused(), name + ": after No the game is still paused");
		check(screen.isRunning && !isAbandoned(screen), name + ": No keeps the run going");
	}

	/** ESC in the confirmation cancels it instead of resuming the game. */
	private static void escCancelsAbandonConfirmation(final Screen screen) throws Exception {
		openAbandon(screen);
		tap(screen, KeyEvent.VK_ESCAPE);
		check(!screen.isConfirmingAbandon(), "ESC closes the abandon confirmation");
		check(screen.isPaused(), "ESC in the confirmation does not resume the game");
		check(screen.isRunning && !isAbandoned(screen), "ESC in the confirmation keeps the run going");
	}

	// --------------------------------------------------------------- Records

	/**
	 * Abandon -> Yes leaves the screen and closes the run in the records
	 * service, exactly like the old bare ESC did. Checked in both modes.
	 */
	private static void abandonClosesTheRecordedRun(final RecordsService records)
			throws Exception {
		int recordsBefore = records.getRecordCount();

		RunSession campaignRun = new RunSession("kan52-campaign");
		records.startRun(campaignRun.getRunId());
		GameScreen campaign = campaign(campaignRun);
		confirmAbandon(campaign);
		check(campaign.isAbandoned(), "GameScreen: Yes abandons the stage");
		check(!campaign.isRunning, "GameScreen: Yes leaves the screen");
		check(!records.enemyDefeated(campaignRun.getRunId(), "after-abandon"),
				"GameScreen: the abandoned run no longer counts defeats");

		RunSession infiniteRun = new RunSession("kan52-infinite");
		records.startRun(infiniteRun.getRunId());
		InfiniteGameScreen infinite = infinite(infiniteRun);
		confirmAbandon(infinite);
		check(infinite.isAbandoned(), "InfiniteGameScreen: Yes abandons the run");
		check(!infinite.isRunning, "InfiniteGameScreen: Yes leaves the screen");
		check(!records.enemyDefeated(infiniteRun.getRunId(), "after-abandon"),
				"InfiniteGameScreen: the abandoned run no longer counts defeats");

		check(records.getRecordCount() == recordsBefore,
				"An abandoned run is not saved as a completed record");
	}

	/** Pausing and resuming must not mark the run abandoned (manual plan 2). */
	private static void resumeDoesNotAbandonTheRun(final RecordsService records) {
		RunSession run = new RunSession("kan52-resume");
		records.startRun(run.getRunId());
		InfiniteGameScreen screen = infinite(run);
		pause(screen);
		tap(screen, KeyEvent.VK_ESCAPE);
		check(!screen.isPaused() && !screen.isAbandoned(), "Pause then resume keeps the run");
		check(records.enemyDefeated(run.getRunId(), "after-resume"),
				"The resumed run still counts defeats");
	}

	/** Time spent paused is not added to the run's play time. */
	private static void pausedTimeIsNotPlayTime(final RecordsService records) throws Exception {
		for (Screen screen : new Screen[] {
				campaign(new RunSession("kan52-time-campaign")),
				infinite(new RunSession("kan52-time-infinite")) }) {
			String name = screen.getClass().getSimpleName();
			RunSession run = runSessionOf(screen);
			update(screen);              // starts the active segment
			Thread.sleep(50);
			pause(screen);               // stops it
			long beforePause = run.getActiveDurationMillis(System.nanoTime());
			Thread.sleep(400);
			long afterPause = run.getActiveDurationMillis(System.nanoTime());
			check(afterPause == beforePause, name + ": paused time is not counted ("
					+ beforePause + " ms before, " + afterPause + " ms after)");

			tap(screen, KeyEvent.VK_ESCAPE);
			update(screen);
			Thread.sleep(50);
			check(run.getActiveDurationMillis(System.nanoTime()) > afterPause,
					name + ": play time counts again after resume");
		}
	}

	// ------------------------------------------------------- Audio and clock

	/** While paused the BGM bus and GameClock are frozen; resume restarts both. */
	private static void pauseFreezesBgmAndClock(final Screen screen) throws Exception {
		String name = screen.getClass().getSimpleName();
		check(!bgmBus().isPaused(), name + ": BGM plays before the pause");

		pause(screen);
		check(bgmBus().isPaused(), name + ": pause pauses the BGM");
		long frozen = GameClock.now();
		Thread.sleep(100);
		check(GameClock.now() == frozen, name + ": GameClock does not move while paused");

		tap(screen, KeyEvent.VK_ESCAPE);
		check(!bgmBus().isPaused(), name + ": resume resumes the BGM");
		Thread.sleep(20);
		check(GameClock.now() > frozen, name + ": GameClock moves again after resume");
	}

	/** Leaving through Abandon must not leave the music or the clock frozen. */
	private static void abandonLeavesBgmAndClockRunning(final RecordsService records)
			throws Exception {
		RunSession run = new RunSession("kan52-audio");
		records.startRun(run.getRunId());
		for (Screen screen : new Screen[] { campaign(run), infinite(run) }) {
			String name = screen.getClass().getSimpleName();
			confirmAbandon(screen);
			check(!bgmBus().isPaused(), name + ": BGM is not left paused after abandoning");
			long now = GameClock.now();
			Thread.sleep(20);
			check(GameClock.now() > now, name + ": GameClock is not left paused after abandoning");
		}
	}

	// --------------------------------------------------------------- Helpers

	private static GameScreen campaign(final RunSession run) {
		GameClock.reset();
		GameScreen screen = new GameScreen(new GameState(1, 0, 3, 0, 0),
				new GameSettings(5, 4, 60, 2000), false, 448, 520, 60, run);
		screen.initialize();
		ready(screen);
		return screen;
	}

	private static InfiniteGameScreen infinite(final RunSession run) {
		GameClock.reset();
		InfiniteGameScreen screen = new InfiniteGameScreen(
				new GameState(1, 0, 3, 0, 0), 448, 520, 60, run);
		screen.initialize();
		ready(screen);
		return screen;
	}

	/** Skips the input delay and marks the screen as running. */
	private static void ready(final Screen screen) {
		screen.inputDelay = Core.getMenuCooldown(0);
		screen.isRunning = true;
		AudioManager.resumeBGM();
	}

	private static void pause(final Screen screen) {
		tap(screen, KeyEvent.VK_ESCAPE);
		check(screen.isPaused(), "ESC opens the pause menu");
	}

	/** Waits for the menu cooldown, then moves the selection once. */
	private static void menuMove(final Screen screen, final int key) throws Exception {
		Thread.sleep(MENU_WAIT);
		tap(screen, key);
	}

	private static void openAbandon(final Screen screen) throws Exception {
		pause(screen);
		menuMove(screen, KeyEvent.VK_UP);
		check(screen.getSelectedPauseOption() == ABANDON, "Abandon run is selected");
		tap(screen, KeyEvent.VK_SPACE);
	}

	private static void confirmAbandon(final Screen screen) throws Exception {
		openAbandon(screen);
		menuMove(screen, KeyEvent.VK_DOWN);
		check(screen.getSelectedAbandonOption() == Screen.ABANDON_YES, "Yes is selected");
		tap(screen, KeyEvent.VK_SPACE);
	}

	/** Presses a key for one frame, then releases it for one frame. */
	private static void tap(final Screen screen, final int code) {
		keyDown(screen, code);
		try {
			update(screen);
		} finally {
			keyUp(screen, code);
		}
		update(screen);
	}

	private static void update(final Screen screen) {
		if (screen.isRunning)
			screen.update();
	}

	private static void keyDown(final Screen screen, final int code) {
		screen.inputManager.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, code));
	}

	private static void keyUp(final Screen screen, final int code) {
		screen.inputManager.keyReleased(keyEvent(KeyEvent.KEY_RELEASED, code));
	}

	private static KeyEvent keyEvent(final int type, final int code) {
		return new KeyEvent(KEY_SOURCE, type, System.currentTimeMillis(), 0,
				code, KeyEvent.CHAR_UNDEFINED);
	}

	private static boolean isAbandoned(final Screen screen) {
		if (screen instanceof GameScreen)
			return ((GameScreen) screen).isAbandoned();
		return ((InfiniteGameScreen) screen).isAbandoned();
	}

	private static RunSession runSessionOf(final Screen screen) throws Exception {
		Field field = screen.getClass().getDeclaredField("runSession");
		field.setAccessible(true);
		return (RunSession) field.get(screen);
	}

	private static AudioBus bgmBus() throws Exception {
		Field field = AudioManager.class.getDeclaredField("bgmBus");
		field.setAccessible(true);
		return (AudioBus) field.get(null);
	}

	private static void setRecordsService(final RecordsService records) throws Exception {
		Field field = Core.class.getDeclaredField("recordsService");
		field.setAccessible(true);
		field.set(null, records);
	}

	private static void setField(final Class<?> type, final Object target,
								 final String name, final Object value) throws Exception {
		Field field = type.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static void check(final boolean condition, final String message) {
		checks++;
		if (!condition)
			throw new AssertionError(message);
	}
}
