package com.kadme.test.util;

import com.kadme.test.model.Point;

/** Validate the ordered boundary of a single room with no holes. */
public final class RoomOutline {
    private RoomOutline() {}

    public enum Verdict {
        SIMPLE, INVALID_POINT, TOO_FEW_VERTICES, ZERO_LENGTH_EDGE,
        ADJACENT_OVERLAP, SELF_INTERSECTION
    }

    public static Verdict check(Point... ring) {
        if (ring == null) return Verdict.INVALID_POINT;
        for (Point p : ring) {
            if (p == null || !Double.isFinite(p.getX()) || !Double.isFinite(p.getY())) {
                return Verdict.INVALID_POINT;
            }
        }
        int n = ring.length;
        // Accept an optional closing point without adding a spurious zero-length edge.
        if (n > 1 && same(ring[0], ring[n - 1])) n--;
        if (n < 3) return Verdict.TOO_FEW_VERTICES;
        for (int i = 0; i < n; i++) {
            if (same(ring[i], ring[(i + 1) % n])) return Verdict.ZERO_LENGTH_EDGE;
        }

        CheckIfIntersect segments = new CheckIfIntersect();
        for (int i = 0; i < n; i++) {
            Point a = ring[i], b = ring[(i + 1) % n], c = ring[(i + 2) % n];
            // AB and BC share B. A second shared point means the outline reverses direction.
            if (segments.doIntersect(a, b, c, c) || segments.doIntersect(b, c, a, a)) {
                return Verdict.ADJACENT_OVERLAP;
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                if (i == 0 && j == n - 1) continue; // first and last edges are neighbours
                if (segments.doIntersect(ring[i], ring[i + 1], ring[j], ring[(j + 1) % n])) {
                    return Verdict.SELF_INTERSECTION;
                }
            }
        }
        return Verdict.SIMPLE;
    }

    private static boolean same(Point a, Point b) {
        // Signed zeros describe the same location.
        return a.getX() == b.getX() && a.getY() == b.getY();
    }
}
