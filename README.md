# Room outline validator · Java

<a id="reject-ambiguous-venue-data-at-import"></a>

## Should an importer repair a room that crosses itself?

The two Birch files contain exactly the same four labelled corners. Connecting A–B–C–D gives a rectangle. Connecting A–C–D–B crosses two walls. A coordinator needs to know which walls to check against the drawing. Sorting the points automatically would hide the discrepancy.

[Compare the ordered file](examples/ordered.tsv) · [Inspect the crossed file](examples/crossed.tsv) · [Read the importer](src/main/java/com/kadme/test/util/VenueReview.java)

This standalone Java study checks one room boundary. Capacity and step-free access still need venue records. The [Studio booking demo](https://simplyharbans.github.io/workspace/#/demo) illustrates how room requirements affect an offer. [Explore all demos](https://simplyharbans.github.io/#demos).

## Try the venue review

A JDK is sufficient. Run the three headless checks from the repository root in a POSIX shell.

```sh
mkdir -p out
main=src/main/java/com/kadme/test
tests=src/test/java/com/kadme/test/util
javac -d out "$main/model/Point.java" "$main/util/CheckIfIntersect.java" "$main/util/RoomOutline.java" "$main/util/VenueReview.java" "$tests/SegmentChecks.java" "$tests/RoomOutlineChecks.java" "$tests/VenueReviewChecks.java"
java -cp out com.kadme.test.util.VenueReviewChecks
java -cp out com.kadme.test.util.SegmentChecks
java -cp out com.kadme.test.util.RoomOutlineChecks
java -cp out com.kadme.test.util.VenueReview examples/ordered.tsv
java -cp out com.kadme.test.util.VenueReview examples/crossed.tsv
```

| Exit | What the coordinator sees |
| --- | --- |
| 0 | The ordered example has a simple boundary with four walls. |
| 1 | The crossed example flags A to C and D to B. This is the expected final result. |
| 2 | Input error. Check the header, labels and coordinates before reviewing the geometry. |

Supply a UTF-8 TSV file for one room with up to 128 corners in boundary order. Use unique vertex labels. The optional closing row must repeat the first vertex and coordinates. Room and vertex labels accept 1–64 ASCII letters, digits, underscores or hyphens. Each coordinate allows up to nine integer and six fractional digits.

## Can this boundary be drawn as a single room?

[RoomOutline](src/main/java/com/kadme/test/util/RoomOutline.java) accepts a straight wall with an extra corner, but flags a wall that doubles back. Non-neighbouring edges must stay disjoint even at their endpoints. Checking pairs of walls takes O(n²) time for a single ring without holes.

The [intersection check](src/main/java/com/kadme/test/util/CheckIfIntersect.java) spends extra computation on exact arithmetic over the supplied double values. This avoids underflow in the orientation test. It cannot recover precision already lost during input or compensate for survey error.

## Run the geometry checks

The commands above cover [15 import checks](src/test/java/com/kadme/test/util/VenueReviewChecks.java), [192 ring variants and nine input checks](src/test/java/com/kadme/test/util/RoomOutlineChecks.java) and [segment tests](src/test/java/com/kadme/test/util/SegmentChecks.java). The ring tests vary the starting corner, direction and scale of each drawing.

## Original desktop study

The [desktop builder](src/main/java/com/kadme/test/service/impl/OutlineBuilderImpl.java) explores a separate problem. It groups unordered segments into a candidate polygon. Its heuristic offers no guarantee of minimum area or containment for arbitrary inputs. The original Java 8 drawing examples require a graphical environment.

![Original outline example](src/main/resources/images/Example%201.JPG)

[Second example](src/main/resources/images/Example%202.JPG) · [Third example](src/main/resources/images/Example%203.JPG) · [Original sketch](src/main/resources/images/firstLineOfThoughts.jpg) · [Check a room schedule](https://github.com/SimplyHarbans/room-conflict-checker)

---

[Portfolio in one minute](https://simplyharbans.github.io/#overview) · [How a counterexample exposes a faulty rule](https://simplyharbans.github.io/blog/one-good-run/)

[Harbans Singh Grewal](https://github.com/SimplyHarbans) · [Software Delivery Intelligence](https://simplyharbans.github.io/ai-engineering/#walkthrough) · [Studio architecture](https://simplyharbans.github.io/timbre/) · [All components](https://simplyharbans.github.io/#projects) · [Engineering blog](https://simplyharbans.github.io/blog/) · [CV](https://simplyharbans.github.io/cv/)
