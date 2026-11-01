package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.ConnectionLines.Segment;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConnectionLinesTest {
    @Test
    void elbowGoesOutUpDownThenIn() {
        List<Segment> segments = ConnectionLines.elbow(0, 0, 56, 54);
        assertEquals(List.of(
                new Segment(16, 16, 30, 16),
                new Segment(30, 16, 30, 70),
                new Segment(30, 70, 72, 70)), segments);
    }

    @Test
    void elbowDropsZeroLengthPieces() {
        // child level with the parent: no vertical piece
        List<Segment> segments = ConnectionLines.elbow(0, 0, 56, 0);
        assertEquals(List.of(new Segment(16, 16, 30, 16), new Segment(30, 16, 72, 16)), segments);
    }

    @Test
    void directIsOneLineBetweenCentres() {
        assertEquals(List.of(new Segment(16, 16, 72, 70)), ConnectionLines.direct(0, 0, 56, 54));
        assertTrue(ConnectionLines.between(0, 0, 56, 54, false).stream().allMatch(Segment::isAxisAligned));
        assertEquals(1, ConnectionLines.between(0, 0, 56, 54, true).size());
    }
}
