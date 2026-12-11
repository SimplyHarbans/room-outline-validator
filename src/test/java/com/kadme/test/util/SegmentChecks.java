package com.kadme.test.util;

import com.kadme.test.model.Point;

public final class SegmentChecks {
    private static final CheckIfIntersect predicate = new CheckIfIntersect();

    private static void check(boolean expected, Point a, Point b, Point c, Point d) {
        Point[][] first = {{a, b}, {b, a}}, second = {{c, d}, {d, c}};
        for (Point[] x : first) for (Point[] y : second) {
            if (predicate.doIntersect(x[0], x[1], y[0], y[1]) != expected ||
                predicate.doIntersect(y[0], y[1], x[0], x[1]) != expected) {
                throw new AssertionError("Unexpected intersection for " + a + b + c + d);
            }
        }
    }

    public static void main(String[] args) {
        for (double s : new double[] {1e-200, 1, 1e200}) {
            Point a = new Point(0, 0), b = new Point(2*s, 2*s);
            Point mid = new Point(s, s), high = new Point(0, 2*s);
            check(true, a, b, high, new Point(2*s, 0));
            check(true, a, b, mid, new Point(3*s, 3*s));
            check(true, a, b, mid, mid);
            check(false, a, b, high, high);
            check(false, a, b, new Point(0, s), new Point(s, 2*s));
            check(false, a, mid, b, new Point(3*s, 3*s));
            check(true, a, mid, mid, b);
        }
        System.out.println("All segment checks passed");
    }
}
