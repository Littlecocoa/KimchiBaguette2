package engine;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * A screen shake moves the game image inside its own box and never into the
 * black letterbox bars around it (PRD I1: "the shake never leaves the
 * letterbox").
 */
public final class ShakeLetterboxTest {

	private static final int AREA_WIDTH = 120;
	private static final int AREA_HEIGHT = 80;
	private static final int IMAGE_WIDTH = 40;
	private static final int IMAGE_HEIGHT = 40;
	private static final int MARGIN_X = (AREA_WIDTH - IMAGE_WIDTH) / 2;
	private static final int MARGIN_Y = (AREA_HEIGHT - IMAGE_HEIGHT) / 2;
	/** Full shake at 2x: MAX_OFFSET 6 logical pixels, 12 on screen. */
	private static final int SHAKE = 12;

	private ShakeLetterboxTest() {
	}

	private static void check(final boolean condition, final String message) {
		if (!condition)
			throw new AssertionError(message);
	}

	/** Presents a solid image shaken by (dx, dy) and returns the surface. */
	private static BufferedImage present(final int dx, final int dy) {
		BufferedImage game = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT,
				BufferedImage.TYPE_INT_RGB);
		Graphics2D g = game.createGraphics();
		g.setColor(Color.GREEN);
		g.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
		g.dispose();

		BufferedImage surface = new BufferedImage(AREA_WIDTH, AREA_HEIGHT,
				BufferedImage.TYPE_INT_RGB);
		Graphics2D s = surface.createGraphics();
		DrawManager.drawShakenImage(s, game, AREA_WIDTH, AREA_HEIGHT,
				MARGIN_X, MARGIN_Y, IMAGE_WIDTH, IMAGE_HEIGHT, MARGIN_X + dx,
				MARGIN_Y + dy, false, null);
		s.dispose();
		return surface;
	}

	private static boolean inImageBox(final int x, final int y) {
		return x >= MARGIN_X && x < MARGIN_X + IMAGE_WIDTH && y >= MARGIN_Y
				&& y < MARGIN_Y + IMAGE_HEIGHT;
	}

	private static void checkBarsStayBlack(final int dx, final int dy) {
		BufferedImage surface = present(dx, dy);
		for (int y = 0; y < AREA_HEIGHT; y++)
			for (int x = 0; x < AREA_WIDTH; x++)
				if (!inImageBox(x, y))
					check((surface.getRGB(x, y) & 0xFFFFFF) == 0,
							"shake (" + dx + ", " + dy + ") drew into the bar at ("
									+ x + ", " + y + ")");
	}

	public static void main(final String[] args) {
		// Still: the image fills its box exactly.
		BufferedImage still = present(0, 0);
		check((still.getRGB(MARGIN_X, MARGIN_Y) & 0xFFFFFF) == 0x00FF00,
				"a still image is drawn at its box");
		checkBarsStayBlack(0, 0);

		// Shaken in every direction: nothing reaches the bars.
		int[][] shakes = { { -SHAKE, 0 }, { SHAKE, 0 }, { 0, -SHAKE },
				{ 0, SHAKE }, { -SHAKE, -SHAKE }, { SHAKE, SHAKE } };
		for (int[] shake : shakes)
			checkBarsStayBlack(shake[0], shake[1]);

		// The picture still moves inside the box: shaken right, the left
		// edge of the box shows black and the image starts further in.
		BufferedImage right = present(SHAKE, 0);
		int midY = MARGIN_Y + IMAGE_HEIGHT / 2;
		check((right.getRGB(MARGIN_X, midY) & 0xFFFFFF) == 0,
				"shaken right, the box's left edge is uncovered");
		check((right.getRGB(MARGIN_X + SHAKE, midY) & 0xFFFFFF) == 0x00FF00,
				"shaken right, the image starts SHAKE pixels in");

		System.out.println("ShakeLetterboxTest passed");
	}
}
