
package screen;

import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import audio.AudioControls;
import audio.AudioManager;
import engine.ControlsConfig;
import engine.Cooldown;
import engine.Core;
import engine.DrawManager;
import engine.InputManager;

import java.awt.Graphics;
import engine.Starfield;

/**
 * Implements a generic screen.
 *
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 *
 */
public class Screen {

	/** Milliseconds until the screen accepts user input. */
	private static final int INPUT_DELAY = 1000;

	/** Draw Manager instance. */
	protected DrawManager drawManager;
	/** Input Manager instance. */
	protected InputManager inputManager;
	/** Application logger. */
	protected Logger logger;

	/** Screen width. */
	protected int width;
	/** Screen height. */
	protected int height;

	private final Starfield starfield;

	/** Frames per second shown on the screen. */
	protected int fps;
	/** Screen insets. */
	protected Insets insets;
	/** Time until the screen accepts user input. */
	protected Cooldown inputDelay;

	/** If the screen is running. */
	protected boolean isRunning;
	/** What kind of screen goes next. */
	protected int returnCode;

	/** Checks if the mute key was held down in the previous frame. */
	private static boolean muteKeyWasDown;

	/** Checks if the pause key (ESC) was held down in the previous frame. */
	private boolean pauseKeyWasDown;
	/** Whether the screen is currently paused. */
	protected boolean paused;

	/** Number of options in the pause menu. */
	private static final int PAUSE_OPTION_COUNT = 3;
	/** Delay between pause menu selections. */
	private static final int PAUSE_SELECTION_TIME = 200;
	/** Currently selected pause menu option. */
	private int selectedPauseOption = 0;
	/** Pause menu option hovered on the previous frame. */
	private int lastHoveredPauseOption = -1;
	/** Previous state of the confirmation key. */
	private boolean pauseSpaceWasDown;
	/** Previous state of the mouse button. */
	private boolean pauseMouseWasDown;
	/** Navigation cooldown independent of the gameplay clock. */
	private Cooldown pauseSelectionCooldown;
	/**
	 * True after "Resume" was picked in the pause menu, until SPACE and the
	 * fire key are both released, so the key that picked Resume cannot fire.
	 */
	private boolean actionKeysLocked;

	/** No answer yet on the abandon confirmation. */
	protected static final int ABANDON_NONE = -1;
	/** The player kept playing. */
	protected static final int ABANDON_NO = 0;
	/** The player confirmed leaving the run. */
	protected static final int ABANDON_YES = 1;
	/** Whether the abandon confirmation is open. */
	private boolean confirmingAbandon;
	/** Selected answer: ABANDON_NO or ABANDON_YES. */
	private int selectedAbandonOption = ABANDON_NO;
	/** Answer hovered on the previous frame, -1 if none. */
	private int lastHoveredAbandonOption = -1;
	/** Previous state of the confirmation key. */
	private boolean abandonSpaceWasDown;
	/** Previous state of the mouse button. */
	private boolean abandonMouseWasDown;

	/**
	 * Constructor, establishes the properties of the screen.
	 *
	 * @param width
	 *            Screen width.
	 * @param height
	 *            Screen height.
	 * @param fps
	 *            Frames per second, frame rate at which the game is run.
	 */
	public Screen(final int width, final int height, final int fps) {
		this.width = width;
		this.height = height;
		this.starfield = new Starfield(width, height);
		this.fps = fps;

		this.drawManager = Core.getDrawManager();
		this.inputManager = Core.getInputManager();
		this.logger = Core.getLogger();
		this.inputDelay = Core.getMenuCooldown(INPUT_DELAY);
		this.inputDelay.reset();
		this.returnCode = 0;
		this.pauseSelectionCooldown =
				Core.getMenuCooldown(PAUSE_SELECTION_TIME);
		this.pauseSelectionCooldown.reset();
	}

	/**
	 * Initializes basic screen properties.
	 */
	public void initialize() {

	}

	/**
	 * Activates the screen.
	 *
	 * @return Next screen code.
	 */
	public int run() {
		this.isRunning = true;
		long previousTime = System.nanoTime();

		while (this.isRunning) {
			long time = System.currentTimeMillis();

			long currentTime = System.nanoTime();
			double deltaSeconds =
					(currentTime - previousTime) / 1_000_000_000.0;
			previousTime = currentTime;

			if (!this.paused) {
				this.starfield.update(deltaSeconds);
			}
			update();

			time = (1000 / this.fps) - (System.currentTimeMillis() - time);
			if (time > 0) {
				try {
					TimeUnit.MILLISECONDS.sleep(time);
				} catch (InterruptedException e) {
					return 0;
				}
			}
		}

		return 0;
	}

	/**
	 * Updates the elements on screen and checks for events.
	 */
	protected void update() {
		handleMuteKey();
	}

	/**
	 * Toggles the mute state when the M key is pressed.
	 * Called from update, so it works on every screen whose update calls
	 * super.update(). Holding the key toggles only once, and the key state
	 * is shared by all screens so a new screen does not toggle it again.
	 * The key state is still updated on screens where usesGlobalMuteKey
	 * returns false.
	 */
	private void handleMuteKey() {
		boolean muteKeyDown = inputManager.isKeyDown(KeyEvent.VK_M);
		if (muteKeyDown && !muteKeyWasDown && usesGlobalMuteKey()
				&& !isMuteKeyBoundElsewhere())
			AudioControls.toggleMute();
		muteKeyWasDown = muteKeyDown;
	}

	/**
	 * Checks whether the M key is also bound to movement or firing.
	 * The global mute key is turned off in that case, so the same key
	 * does not move or fire and toggle the mute state at once.
	 *
	 * @return True if M is used by another control.
	 */
	private static boolean isMuteKeyBoundElsewhere() {
		return ControlsConfig.getKey(ControlsConfig.LEFT) == KeyEvent.VK_M
				|| ControlsConfig.getKey(ControlsConfig.RIGHT) == KeyEvent.VK_M
				|| ControlsConfig.getKey(ControlsConfig.FIRE) == KeyEvent.VK_M;
	}

	/**
	 * Checks if the M key toggles the global mute on this screen.
	 * Screens that handle the M key themselves can return false.
	 *
	 * @return True if the M key toggles the global mute.
	 */
	protected boolean usesGlobalMuteKey() {
		return true;
	}

	/**
	 * Getter for screen width.
	 *
	 * @return Screen width.
	 */
	public final int getWidth() {
		return this.width;
	}

	/**
	 * Getter for screen height.
	 *
	 * @return Screen height.
	 */
	public final int getHeight() {
		return this.height;
	}

	public final void drawBackground(final Graphics graphics) {
		this.starfield.draw(graphics);
	}

	/**
	 * Checks whether the pause key (ESC) was just pressed on this frame.
	 * Edge-triggered: holding ESC returns true only once.
	 *
	 * @return True on the rising edge of ESC.
	 */
	protected final boolean isPauseKeyJustPressed() {
		boolean pauseKeyDown = inputManager.isKeyDown(KeyEvent.VK_ESCAPE);
		boolean justPressed = pauseKeyDown && !this.pauseKeyWasDown;
		this.pauseKeyWasDown = pauseKeyDown;
		return justPressed;
	}

	/**
	 * Toggles the pause state on or off.
	 */
	protected void togglePause() {
		this.paused = !this.paused;

		if (this.paused) {
			this.selectedPauseOption = 0;
			this.lastHoveredPauseOption = -1;
			this.pauseSelectionCooldown.reset();

			this.pauseSpaceWasDown =
					inputManager.isKeyDown(KeyEvent.VK_SPACE);

			this.pauseMouseWasDown =
					inputManager.isMousePressed();
		}
	}

	/**
	 * Locks SPACE and the fire key until the player releases them. Called when
	 * the game resumes from the pause menu, because the key that picked
	 * "Resume" is usually SPACE, which is also the default fire key.
	 */
	protected final void lockActionKeysUntilReleased() {
		this.actionKeysLocked = true;
	}

	/**
	 * Checks whether the action keys are still locked after a resume. The lock
	 * ends on the first frame where SPACE and the fire key are both up. Call it
	 * once per gameplay frame.
	 *
	 * @return True while the key that picked "Resume" is still held.
	 */
	protected final boolean areActionKeysLocked() {
		if (this.actionKeysLocked
				&& !inputManager.isKeyDown(KeyEvent.VK_SPACE)
				&& !inputManager.isKeyDown(
				ControlsConfig.getKey(ControlsConfig.FIRE)))
			this.actionKeysLocked = false;
		return this.actionKeysLocked;
	}

	/**
	 * Returns whether the screen is currently paused.
	 *
	 * @return True if paused.
	 */
	public final boolean isPaused() {
		return this.paused;
	}

	/**
	 * Returns the currently selected pause menu option.
	 */
	public final int getSelectedPauseOption() {
		return this.selectedPauseOption;
	}

    /**
     * Opens settings from the pause menu without leaving
     * or reinitializing the current game.
     */
    protected final void openPauseSettings() {
        int nextScreen = 4;

        try {
            while (nextScreen >= 4 && nextScreen <= 7) {
                Screen settingsScreen;

                switch (nextScreen) {
                    case 4:
                        settingsScreen = new SettingsScreen(
                                this.width, this.height, this.fps);
                        break;

                    case 5:
                        settingsScreen = new AudioControlScreen(
                                this.width, this.height, this.fps);
                        break;

                    case 6:
                        settingsScreen = new ControlsSettingsScreen(
                                this.width, this.height, this.fps);
                        break;

                    case 7:
                        settingsScreen = new GameplaySettingsScreen(
                                this.width, this.height, this.fps);
                        break;

                    default:
                        return;
                }

                settingsScreen.initialize();
                nextScreen = settingsScreen.run();
            }
        } finally {
            // Ignore keys and clicks held when returning to pause.
            this.pauseKeyWasDown =
                    inputManager.isKeyDown(KeyEvent.VK_ESCAPE);

            this.pauseSpaceWasDown =
                    inputManager.isKeyDown(KeyEvent.VK_SPACE);

            this.pauseMouseWasDown =
                    inputManager.isMousePressed();

            this.lastHoveredPauseOption =
                    drawManager.getPauseMenuOptionAt(
                            this, inputManager.getMouseX(),
                            inputManager.getMouseY());

            this.pauseSelectionCooldown.reset();
        }
    }

	/**
	 * Opens the "abandon this run?" confirmation, with "No" selected.
	 */
	protected final void openAbandonConfirm() {
		this.confirmingAbandon = true;
		this.selectedAbandonOption = ABANDON_NO;
		this.lastHoveredAbandonOption = -1;
		this.pauseSelectionCooldown.reset();
		// Keys and clicks already held (the one that opened it) do not count.
		this.abandonSpaceWasDown = inputManager.isKeyDown(KeyEvent.VK_SPACE);
		this.abandonMouseWasDown = inputManager.isMousePressed();
	}

	/**
	 * Returns whether the abandon confirmation is open.
	 *
	 * @return True if it is open.
	 */
	public final boolean isConfirmingAbandon() {
		return this.confirmingAbandon;
	}

	/**
	 * Returns the answer currently selected in the abandon confirmation.
	 *
	 * @return ABANDON_NO or ABANDON_YES.
	 */
	public final int getSelectedAbandonOption() {
		return this.selectedAbandonOption;
	}

	/**
	 * Handles the abandon confirmation: up/down and Space, mouse hover and
	 * click, and ESC to cancel. The confirmation closes on "No" or ESC.
	 *
	 * @param escapePressed
	 *            Whether ESC was just pressed on this frame.
	 * @return ABANDON_YES to leave the run, ABANDON_NO if it was cancelled,
	 *         ABANDON_NONE while the player has not answered.
	 */
	protected final int updateAbandonConfirm(final boolean escapePressed) {
		if (escapePressed) {
			AudioManager.playSFX("audio/sfx/menu_back.wav");
			this.confirmingAbandon = false;
			return ABANDON_NO;
		}

		int hovered = drawManager.getAbandonConfirmOptionAt(this,
				inputManager.getMouseX(), inputManager.getMouseY());
		if (hovered != this.lastHoveredAbandonOption) {
			this.lastHoveredAbandonOption = hovered;
			if (hovered != -1 && hovered != this.selectedAbandonOption) {
				this.selectedAbandonOption = hovered;
				AudioManager.playSFX("audio/sfx/menu_move.wav");
			}
		}

		boolean mouseDown = inputManager.isMousePressed();
		boolean newClick = mouseDown && !this.abandonMouseWasDown;
		this.abandonMouseWasDown = mouseDown;
		boolean spaceDown = inputManager.isKeyDown(KeyEvent.VK_SPACE);
		boolean newSpacePress = spaceDown && !this.abandonSpaceWasDown;
		this.abandonSpaceWasDown = spaceDown;

		if (newClick && hovered != -1) {
			this.selectedAbandonOption = hovered;
			return answerAbandonConfirm();
		}
		if (newSpacePress)
			return answerAbandonConfirm();

		if (!this.pauseSelectionCooldown.checkFinished())
			return ABANDON_NONE;

		boolean up = inputManager.isKeyDown(KeyEvent.VK_UP)
				|| inputManager.isKeyDown(KeyEvent.VK_W);
		boolean down = inputManager.isKeyDown(KeyEvent.VK_DOWN)
				|| inputManager.isKeyDown(KeyEvent.VK_S);
		if (up || down) {
			// Two answers only, so both directions switch between them.
			this.selectedAbandonOption = this.selectedAbandonOption == ABANDON_YES
					? ABANDON_NO : ABANDON_YES;
			this.pauseSelectionCooldown.reset();
			AudioManager.playSFX("audio/sfx/menu_move.wav");
		}
		return ABANDON_NONE;
	}

	/** Applies the selected answer. */
	private int answerAbandonConfirm() {
		if (this.selectedAbandonOption == ABANDON_YES) {
			AudioManager.playSFX("audio/sfx/menu_select.wav");
			return ABANDON_YES;
		}
		AudioManager.playSFX("audio/sfx/menu_back.wav");
		this.confirmingAbandon = false;
		return ABANDON_NO;
	}

	/**
	 * Handles keyboard and mouse navigation in the pause menu.
	 *
	 * @return Confirmed option, or -1 if no option was confirmed.
	 */
	protected final int updatePauseMenu() {

		// Mouse navigation.
		int hoveredOption = drawManager.getPauseMenuOptionAt(
				this, inputManager.getMouseX(),
				inputManager.getMouseY());

		if (hoveredOption != this.lastHoveredPauseOption) {
			this.lastHoveredPauseOption = hoveredOption;

			if (hoveredOption != -1
					&& hoveredOption != this.selectedPauseOption) {

				this.selectedPauseOption = hoveredOption;
				AudioManager.playSFX("audio/sfx/menu_move.wav");
			}
		}

		// Detect a new mouse click.
		boolean mouseDown = inputManager.isMousePressed();
		boolean newClick = mouseDown && !this.pauseMouseWasDown;
		this.pauseMouseWasDown = mouseDown;

		// Detect a new Space press.
		boolean spaceDown = inputManager.isKeyDown(KeyEvent.VK_SPACE);
		boolean newSpacePress = spaceDown && !this.pauseSpaceWasDown;
		this.pauseSpaceWasDown = spaceDown;

		// Confirm with the mouse.
		if (newClick && hoveredOption != -1) {
			this.selectedPauseOption = hoveredOption;
			AudioManager.playSFX("audio/sfx/menu_select.wav");
			return this.selectedPauseOption;
		}

		// Confirm with Space.
		if (newSpacePress) {
			AudioManager.playSFX("audio/sfx/menu_select.wav");
			return this.selectedPauseOption;
		}

		// Keyboard navigation.
		if (!this.pauseSelectionCooldown.checkFinished()) {
			return -1;
		}

		if (inputManager.isKeyDown(KeyEvent.VK_UP)
				|| inputManager.isKeyDown(KeyEvent.VK_W)) {

			this.selectedPauseOption =
					(this.selectedPauseOption - 1
							+ PAUSE_OPTION_COUNT) % PAUSE_OPTION_COUNT;

			this.pauseSelectionCooldown.reset();
			AudioManager.playSFX("audio/sfx/menu_move.wav");

		} else if (inputManager.isKeyDown(KeyEvent.VK_DOWN)
				|| inputManager.isKeyDown(KeyEvent.VK_S)) {

			this.selectedPauseOption =
					(this.selectedPauseOption + 1)
							% PAUSE_OPTION_COUNT;

			this.pauseSelectionCooldown.reset();
			AudioManager.playSFX("audio/sfx/menu_move.wav");
		}

		return -1;
	}
}
