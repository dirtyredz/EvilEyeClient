package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * The centre lines joining a parent advancement to a child, in tree coordinates. Pure; unit-tested.
 * Positions are widget origins; the 26 pixel frame sits 3 pixels in from the origin.
 */
public final class ConnectionLines {
    private static final int FRAME_CENTER = 3 + 13;
    private static final int JUNCTION = 30;

    private ConnectionLines() {
    }

    /** A straight piece of a connection; axis-aligned unless it came from {@link #direct}. */
    public record Segment(int x1, int y1, int x2, int y2) {
        public boolean isEmpty() {
            return x1 == x2 && y1 == y2;
        }

        public boolean isAxisAligned() {
            return x1 == x2 || y1 == y2;
        }
    }

    /** Out of the parent, along to a junction beside it, up or down, then into the child. */
    public static List<Segment> elbow(int parentX, int parentY, int childX, int childY) {
        int fromX = parentX + FRAME_CENTER;
        int fromY = parentY + FRAME_CENTER;
        int junctionX = parentX + JUNCTION;
        int toX = childX + FRAME_CENTER;
        int toY = childY + FRAME_CENTER;
        List<Segment> segments = new ArrayList<>(3);
        add(segments, new Segment(fromX, fromY, junctionX, fromY));
        add(segments, new Segment(junctionX, fromY, junctionX, toY));
        add(segments, new Segment(junctionX, toY, toX, toY));
        return segments;
    }

    /** One straight line between the two frame centres. */
    public static List<Segment> direct(int parentX, int parentY, int childX, int childY) {
        List<Segment> segments = new ArrayList<>(1);
        add(segments, new Segment(parentX + FRAME_CENTER, parentY + FRAME_CENTER,
                childX + FRAME_CENTER, childY + FRAME_CENTER));
        return segments;
    }

    public static List<Segment> between(int parentX, int parentY, int childX, int childY, boolean direct) {
        return direct ? direct(parentX, parentY, childX, childY) : elbow(parentX, parentY, childX, childY);
    }

    private static void add(List<Segment> segments, Segment segment) {
        if (!segment.isEmpty()) {
            segments.add(segment);
        }
    }
}
