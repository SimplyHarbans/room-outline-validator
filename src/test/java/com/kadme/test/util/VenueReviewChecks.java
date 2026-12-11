package com.kadme.test.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static com.kadme.test.util.RoomOutline.Verdict.*;

public final class VenueReviewChecks {
    private static List<String> drawing(String... points) {
        List<String> rows = new ArrayList<>();
        rows.add("room\tvertex\tx\ty");
        for (String point : points) rows.add("Birch\t" + point.replace(' ', '\t'));
        return rows;
    }

    private static void check(RoomOutline.Verdict expected, String text, String... points) {
        VenueReview.Report report = VenueReview.review(drawing(points));
        if (report.verdict != expected || !report.message.contains(text) ||
                !report.message.contains("Capacity and step-free access require venue records")) {
            throw new AssertionError(report.message);
        }
    }

    private static void reject(List<String> input) {
        try {
            VenueReview.review(input);
            throw new AssertionError("Accepted malformed drawing " + input);
        } catch (IllegalArgumentException expected) {
            // No geometric verdict is meaningful for a malformed import.
        }
    }

    public static void main(String[] args) {
        String a = "A 0 0", b = "B 4 0", c = "C 4 3", d = "D 0 3";
        check(SIMPLE, "4 walls", a, b, c, d);
        check(SIMPLE, "4 walls", a, b, c, d, "A -0.0 0");
        check(SELF_INTERSECTION, "A to C and D to B", a, c, d, b);
        check(SELF_INTERSECTION, "C to A and B to D", c, a, b, d);
        check(SELF_INTERSECTION, "D to B and C to A", a, d, b, c);
        check(ADJACENT_OVERLAP, "A to B and B to E", a, b, "E 2 0", d);
        check(ZERO_LENGTH_EDGE, "B to E", a, b, "E 4 0", d);
        check(TOO_FEW_VERTICES, "three corners", a, b);
        reject(drawing(a, b, "C 1 NaN"));
        reject(drawing(a, b, "C 0 1.0000001"));
        reject(drawing(a, b, "B 4 3"));
        reject(drawing(a, b, c, "D 0 0"));
        reject(Arrays.asList("room\tvertex\tx\ty", "Birch\tA\t0\t0", "Cedar\tB\t1\t1"));
        reject(drawing());
        List<String> many = drawing();
        for (int i = 0; i < 129; i++) many.add("Birch\tV" + i + "\t" + i + "\t1");
        reject(many);
        System.out.println("Passed 15 venue import checks");
    }
}
