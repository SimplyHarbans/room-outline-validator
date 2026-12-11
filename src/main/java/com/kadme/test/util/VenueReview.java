package com.kadme.test.util;

import com.kadme.test.model.Point;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Translate a single imported boundary back to the wall labels a coordinator can locate. */
public final class VenueReview {
    private VenueReview() {}

    public static final class Report {
        public final RoomOutline.Verdict verdict;
        public final String message;

        private Report(RoomOutline.Verdict verdict, String room, String finding) {
            this.verdict = verdict;
            this.message = room + " | " + finding + " Capacity and step-free access require venue records.";
        }
    }

    private static double coordinate(String value, int line) {
        // The import format deliberately limits precision and rejects unit suffixes and infinities.
        if (!value.matches("-?[0-9]{1,9}([.][0-9]{1,6})?")) {
            throw new IllegalArgumentException("Line " + line + " requires decimal coordinates");
        }
        return Double.parseDouble(value);
    }

    private static String wall(List<String> labels, int i) {
        return labels.get(i) + " to " + labels.get((i + 1) % labels.size());
    }

    public static Report review(List<String> lines) {
        if (lines.size() < 2 || lines.size() > 130 || !"room\tvertex\tx\ty".equals(lines.get(0))) {
            throw new IllegalArgumentException("Expected a header and one room with up to 128 corners");
        }
        List<Point> points = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String room = null;
        for (int i = 1; i < lines.size(); i++) {
            String[] row = lines.get(i).split("\t", -1);
            if (row.length != 4 || !row[0].matches("[A-Za-z0-9_-]{1,64}") ||
                    !row[1].matches("[A-Za-z0-9_-]{1,64}")) {
                throw new IllegalArgumentException("Line " + (i + 1) + " needs room, vertex, x and y");
            }
            if (room == null) room = row[0];
            if (!row[0].equals(room)) throw new IllegalArgumentException("Use one room per file");
            double x = coordinate(row[2], i + 1), y = coordinate(row[3], i + 1);
            if (i == lines.size() - 1 && !points.isEmpty() &&
                    points.get(0).getX() == x && points.get(0).getY() == y) {
                if (!labels.get(0).equals(row[1])) {
                    throw new IllegalArgumentException("Use the opening vertex label to close the room");
                }
                break;
            }
            if (!seen.add(row[1])) throw new IllegalArgumentException("Repeated vertex label on line " + (i + 1));
            points.add(new Point(x, y));
            labels.add(row[1]);
        }
        if (points.size() > 128) throw new IllegalArgumentException("Maximum 128 corners");
        RoomOutline.Inspection result = RoomOutline.inspect(points.toArray(new Point[0]));
        String finding;
        switch (result.verdict) {
            case SIMPLE:
                finding = "Simple boundary with " + points.size() + " walls.";
                break;
            case SELF_INTERSECTION:
                finding = "Review the drawing. Non-neighbouring walls " + wall(labels, result.edge) +
                        " and " + wall(labels, result.otherEdge) + " intersect or touch.";
                break;
            case ADJACENT_OVERLAP:
                finding = "Review the drawing. Walls " + wall(labels, result.edge) +
                        " and " + wall(labels, result.otherEdge) + " double back.";
                break;
            case ZERO_LENGTH_EDGE:
                finding = "Review the drawing. Wall " + wall(labels, result.edge) + " has zero length.";
                break;
            case TOO_FEW_VERTICES:
                finding = "Review the drawing. At least three corners are required.";
                break;
            default:
                throw new IllegalArgumentException("Invalid point in drawing");
        }
        return new Report(result.verdict, room, finding);
    }

    public static void main(String[] args) {
        try {
            if (args.length != 1) throw new IllegalArgumentException("Supply one TSV file");
            Report report = review(Files.readAllLines(Paths.get(args[0])));
            System.out.println(report.message);
            if (report.verdict != RoomOutline.Verdict.SIMPLE) System.exit(1);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Cannot review the drawing. " + error.getMessage());
            System.exit(2);
        }
    }
}
