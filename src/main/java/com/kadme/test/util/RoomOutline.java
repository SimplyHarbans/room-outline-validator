package com.kadme.test.util;

import com.kadme.test.model.Point;

/** Validate the ordered boundary of a single room with no holes. */
public final class RoomOutline {
    private RoomOutline() {}

    public enum Verdict {
        SIMPLE, INVALID_POINT, TOO_FEW_VERTICES, ZERO_LENGTH_EDGE,
        ADJACENT_OVERLAP, SELF_INTERSECTION
    }

    /** Edges use the zero-based index of their starting vertex. -1 means no edge applies. */
    public static final class Inspection {
        public final Verdict verdict;
        public final int edge;
        public final int otherEdge;

        private Inspection(Verdict verdict, int edge, int otherEdge) {
            this.verdict = verdict;
            this.edge = edge;
            this.otherEdge = otherEdge;
        }
    }

    public static Verdict check(Point... ring) {
        return inspect(ring).verdict;
    }

    public static Inspection inspect(Point... ring) {
        if (ring == null) return new Inspection(Verdict.INVALID_POINT, -1, -1);
        for (Point p : ring) {
            if (p == null || !Double.isFinite(p.getX()) || !Double.isFinite(p.getY())) {
                return new Inspection(Verdict.INVALID_POINT, -1, -1);
            }
        }
        int n = ring.length;
        // Accept an optional closing point without adding a spurious zero-length edge.
        if (n > 1 && same(ring[0], ring[n - 1])) n--;
        if (n < 3) return new Inspection(Verdict.TOO_FEW_VERTICES, -1, -1);
        for (int i = 0; i < n; i++) {
            if (same(ring[i], ring[(i + 1) % n])) return new Inspection(Verdict.ZERO_LENGTH_EDGE, i, -1);
        }

        CheckIfIntersect segments = new CheckIfIntersect();
        for (int i = 0; i < n; i++) {
            Point a = ring[i], b = ring[(i + 1) % n], c = ring[(i + 2) % n];
            // AB and BC share B. A second shared point means the outline reverses direction.
            if (segments.doIntersect(a, b, c, c) || segments.doIntersect(b, c, a, a)) {
                return new Inspection(Verdict.ADJACENT_OVERLAP, i, (i + 1) % n);
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                if (i == 0 && j == n - 1) continue; // first and last edges are neighbours
                if (segments.doIntersect(ring[i], ring[i + 1], ring[j], ring[(j + 1) % n])) {
                    return new Inspection(Verdict.SELF_INTERSECTION, i, j);
                }
            }
        }
        return new Inspection(Verdict.SIMPLE, -1, -1);
    }

    private static boolean same(Point a, Point b) {
        // Signed zeros describe the same location.
        return a.getX() == b.getX() && a.getY() == b.getY();
    }
}
