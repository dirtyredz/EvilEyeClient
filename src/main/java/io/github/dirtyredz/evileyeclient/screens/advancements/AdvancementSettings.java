package io.github.dirtyredz.evileyeclient.screens.advancements;

/**
 * Validated settings for the full-size advancements screen. Defaults are the pack's Better Advancements
 * configuration. Colours are 0xRRGGBB.
 *
 * @param uncompletedIconColor        tint of the frame around an unfinished advancement's icon
 * @param uncompletedTitleColor       tint of the hover title bar for the unfinished part of an advancement
 * @param completedIconColor          tint of the frame around a finished advancement's icon
 * @param completedTitleColor         tint of the hover title bar for the finished part of an advancement
 * @param backgroundFade              dim the tree while a widget is hovered
 * @param showDebugCoordinates        show the tree coordinate under the mouse
 * @param orderTabsAlphabetically     sort tabs by title instead of the server order
 * @param uiScaling                   1..100, percent of the screen the window fills
 * @param criteriaDetail              which criteria the hover tooltip lists
 * @param criteriaDetailRequiresShift list criteria only while Shift is held
 * @param drawDirectLines             connect parent and child with one straight line instead of an elbow
 * @param hideLines                   draw no connection lines
 * @param completedLineColor          colour of lines leading to a finished advancement
 * @param uncompletedLineColor        colour of lines leading to an unfinished advancement
 * @param colorWholeCriteriaText      colour the criterion name, not just its marker
 * @param criteriaRotationSpeed       1..10, how fast long criteria lists page through
 */
public record AdvancementSettings(int uncompletedIconColor, int uncompletedTitleColor, int completedIconColor,
                                  int completedTitleColor, boolean backgroundFade, boolean showDebugCoordinates,
                                  boolean orderTabsAlphabetically, int uiScaling, CriteriaDetail criteriaDetail,
                                  boolean criteriaDetailRequiresShift, boolean drawDirectLines, boolean hideLines,
                                  int completedLineColor, int uncompletedLineColor, boolean colorWholeCriteriaText,
                                  int criteriaRotationSpeed) {
    public static final AdvancementSettings DEFAULT = new AdvancementSettings(0xFFFFFF, 0x0489C1, 0xDBA213, 0xDBA213,
            true, false, false, 100, CriteriaDetail.DEFAULT, false, false, false, 0xFFFFFF, 0xFFFFFF, false, 3);

    /** Which criteria of a partly finished advancement the tooltip lists. */
    public enum CriteriaDetail {
        /** Vanilla: none. */
        OFF(false, false),
        /** The ones already obtained. */
        DEFAULT(true, false),
        /** Only the ones still missing. */
        SPOILER(false, true),
        /** Both. */
        ALL(true, true);

        private final boolean obtained;
        private final boolean unobtained;

        CriteriaDetail(boolean obtained, boolean unobtained) {
            this.obtained = obtained;
            this.unobtained = unobtained;
        }

        public boolean showObtained() {
            return obtained;
        }

        public boolean showUnobtained() {
            return unobtained;
        }
    }
}
