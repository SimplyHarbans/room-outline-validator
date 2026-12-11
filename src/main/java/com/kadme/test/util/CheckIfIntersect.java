package com.kadme.test.util;

import com.kadme.test.model.Point;
import java.math.BigDecimal;

/** Closed segments. Touching endpoints, overlapping and point segments count. */
public class CheckIfIntersect {
    public boolean doIntersect(Point a, Point b, Point c, Point d) {
        int abc = orientation(a, b, c);
        int abd = orientation(a, b, d);
        int cda = orientation(c, d, a);
        int cdb = orientation(c, d, b);
        if (abc == 0 && inBox(a, b, c)) return true;
        if (abd == 0 && inBox(a, b, d)) return true;
        if (cda == 0 && inBox(c, d, a)) return true;
        if (cdb == 0 && inBox(c, d, b)) return true;
        return abc * abd < 0 && cda * cdb < 0;
    }

    // Use the exact finite double values. A product can underflow even when
    // all the input coordinates are representable and distinct.
    private static int orientation(Point a, Point b, Point c) {
        BigDecimal ax = new BigDecimal(a.getX()), ay = new BigDecimal(a.getY());
        BigDecimal bx = new BigDecimal(b.getX()).subtract(ax);
        BigDecimal by = new BigDecimal(b.getY()).subtract(ay);
        BigDecimal cx = new BigDecimal(c.getX()).subtract(ax);
        BigDecimal cy = new BigDecimal(c.getY()).subtract(ay);
        return bx.multiply(cy).compareTo(by.multiply(cx));
    }

    private static boolean inBox(Point a, Point b, Point p) {
        return Math.min(a.getX(), b.getX()) <= p.getX() && p.getX() <= Math.max(a.getX(), b.getX())
            && Math.min(a.getY(), b.getY()) <= p.getY() && p.getY() <= Math.max(a.getY(), b.getY());
    }
}
