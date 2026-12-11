package com.kadme.test.util;

import com.kadme.test.model.Point;
import com.kadme.test.util.RoomOutline.Verdict;

import static com.kadme.test.util.RoomOutline.Verdict.*;

/** Run the fixtures in both directions, across every possible choice of first vertex. */
public final class RoomOutlineChecks {
    private static void expect(String name, Verdict expected, Point... ring) {
        Verdict actual = RoomOutline.check(ring);
        if (actual != expected) {
            throw new AssertionError(name + " expected " + expected + " but got " + actual);
        }
    }

    private static int fixture(String name, Verdict expected, double... xy) {
        int n = xy.length / 2;
        int cases = 0;
        for (double scale : new double[] {1e-200, 1, 1e200}) {
            for (int direction : new int[] {-1, 1}) {
                for (int first = 0; first < n; first++) {
                    Point[] ring = new Point[n];
                    for (int i = 0; i < n; i++) {
                        int k = 2 * Math.floorMod(first + direction * i, n);
                        ring[i] = new Point(xy[k] * scale, xy[k + 1] * scale);
                    }
                    expect(name + " at " + scale + ", first " + first + ", step " + direction,
                            expected, ring);
                    cases++;
                }
            }
        }
        return cases;
    }

    public static void main(String[] args) {
        int count = fixture("rectangle", SIMPLE, 0,0, 4,0, 4,2, 0,2);
        count += fixture("L shape", SIMPLE, 0,0, 4,0, 4,1, 1,1, 1,3, 0,3);
        count += fixture("straight wall with extra point", SIMPLE, 0,0, 1,0, 2,0, 2,2, 0,2);
        count += fixture("bow tie", SELF_INTERSECTION, 0,0, 2,2, 0,2, 2,0);
        count += fixture("corner touches opposite wall", SELF_INTERSECTION, 0,0, 4,0, 4,4, 2,0, 0,4);
        count += fixture("backtracking", ADJACENT_OVERLAP, 0,0, 4,0, 2,0, 2,2, 0,2);
        count += fixture("flat triangle", ADJACENT_OVERLAP, 0,0, 1,0, 2,0);

        Point origin = new Point(0, 0), x = new Point(1, 0), y = new Point(0, 1);
        expect("explicit closing point", SIMPLE, origin, x, y, new Point(-0.0, 0));
        expect("repeated point", ZERO_LENGTH_EDGE, origin, x, x, y);
        expect("repeated closing point", ZERO_LENGTH_EDGE, origin, x, y, origin, origin);
        expect("signed zero", ZERO_LENGTH_EDGE, origin, new Point(-0.0, 0), x, y);
        expect("empty", TOO_FEW_VERTICES);
        expect("two points", TOO_FEW_VERTICES, x, y, x);
        expect("missing vertex", INVALID_POINT, x, null, y);
        expect("infinite", INVALID_POINT, x, new Point(0, Double.POSITIVE_INFINITY), y);
        expect("NaN", INVALID_POINT, x, y, new Point(Double.NaN, 0));
        System.out.println("Passed " + count + " ring variants and 9 input checks");
    }
}
