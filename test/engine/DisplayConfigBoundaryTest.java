package engine;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisplayConfigBoundaryTest {

    /** The game's logical size. */
    private static final int LOGICAL_WIDTH = 448;
    private static final int LOGICAL_HEIGHT = 520;

    @ParameterizedTest(name = "setScale({0}) -> {1}")
    @CsvSource({
        "0, 1",
        "1, 1",
        "2, 2",
        "3, 3",
        "4, 3"
    })
    void setScaleClampsToValidRange(int input, int expected) {
        int originalScale = DisplayConfig.getScale();

        try {
            DisplayConfig.setScale(input);
            assertEquals(expected, DisplayConfig.getScale());
        } finally {
            DisplayConfig.setScale(originalScale);
        }
    }

    /**
     * PRD §6.4 / KAN-62: the image a fullscreen area gets, computed the way
     * DrawManager.present does. Filled screens keep the aspect ratio and
     * centre the image; screens with room to spare stay at a whole scale.
     */
    @ParameterizedTest(name = "{0}x{1} -> {3}x{4}, margin {5}/{6}, filled={2}")
    @CsvSource({
        // KAN-62 reference screen: 846x982, side letterbox 333.
        "1512,  982, true,   846,  982, 333,   0",
        // MacBook Air 13 default (looks like 1440x900).
        "1440,  900, true,   775,  900, 332,   0",
        "1280,  800, true,   689,  800, 295,   0",
        // Room for 2x at 96% coverage: stays pixel-exact, letterboxed.
        "1920, 1080, false,  896, 1040, 512,  20",
        // Exactly 3x: no fill, no letterbox.
        "1344, 1560, false, 1344, 1560,   0,   0"
    })
    void fullscreenLayoutFillsKeepingAspect(int areaWidth, int areaHeight,
            boolean expectedFill, int expectedWidth, int expectedHeight,
            int expectedMarginX, int expectedMarginY) {
        int scale = DrawManager.integerScale(areaWidth, areaHeight,
                LOGICAL_WIDTH, LOGICAL_HEIGHT);
        boolean filling = DrawManager.fillsBetter(areaWidth, areaHeight,
                LOGICAL_WIDTH, LOGICAL_HEIGHT, scale);
        int imageWidth = LOGICAL_WIDTH * scale;
        int imageHeight = LOGICAL_HEIGHT * scale;
        if (filling) {
            double fit = DrawManager.fittingScale(areaWidth, areaHeight,
                    LOGICAL_WIDTH, LOGICAL_HEIGHT);
            imageWidth = Math.min(areaWidth,
                    (int) Math.round(LOGICAL_WIDTH * fit));
            imageHeight = Math.min(areaHeight,
                    (int) Math.round(LOGICAL_HEIGHT * fit));
        }

        assertEquals(expectedFill, filling, "filled");
        assertEquals(expectedWidth, imageWidth, "image width");
        assertEquals(expectedHeight, imageHeight, "image height");
        assertEquals(expectedMarginX,
                DrawManager.letterbox(areaWidth, imageWidth), "margin x");
        assertEquals(expectedMarginY,
                DrawManager.letterbox(areaHeight, imageHeight), "margin y");

        // Aspect ratio kept within one pixel of rounding.
        double expectedRatio = (double) LOGICAL_WIDTH / LOGICAL_HEIGHT;
        assertEquals(expectedRatio * imageHeight, imageWidth, 1.0,
                "aspect ratio");
    }
}
