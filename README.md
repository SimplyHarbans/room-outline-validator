# Room Outline Validator

**Harbans Singh Grewal** · Technical Lead & Solutions Architect · [End-to-end Software Delivery Intelligence](https://simplyharbans.github.io/ai-engineering/#lifecycle) · [CV](https://simplyharbans.github.io/cv/)

**Input validation · Java**

I validate venue geometry before a room enters the scheduling workflow. When the input admits conflicting interpretations, the importer reports the offending walls and preserves the source.

[Run Studio](https://simplyharbans.github.io/workspace/#/demo) · [Spring AI traces and private launch](https://simplyharbans.github.io/studio-ai/) · [Architecture](https://simplyharbans.github.io/timbre/) · [All components](https://simplyharbans.github.io/#projects) · [Port Call](https://simplyharbans.github.io/port-call/) · [Engineering blog](https://simplyharbans.github.io/blog/)

## Reject ambiguous venue data at import

Compare the [ordered](examples/ordered.tsv) and [crossed](examples/crossed.tsv) inputs. Check the conflicting walls and confirm the source stays unchanged. The tool cannot infer which order the venue intended.

The [schedule checker](https://github.com/SimplyHarbans/room-conflict-checker) answers a separate question about overlap. The two exercises share a fictional room, with no runtime dependency.

---

A venue sends four corners for Birch. The imported drawing crosses itself. Which walls should the coordinator check with the venue?

This Java example uses a fictional room from [Timbre](https://github.com/SimplyHarbans/timbre-studio). It names the affected walls and leaves the original file untouched. A valid outline cannot establish step-free access or capacity. A separate [calendar review](https://github.com/SimplyHarbans/room-conflict-checker) checks time conflicts for the same sample room.

## Try the venue review

A JDK is sufficient. Run from the repository root.

```sh
mkdir -p out
javac -d out src/main/java/com/kadme/test/model/Point.java src/main/java/com/kadme/test/util/CheckIfIntersect.java src/main/java/com/kadme/test/util/RoomOutline.java src/main/java/com/kadme/test/util/VenueReview.java src/test/java/com/kadme/test/util/VenueReviewChecks.java
java -cp out com.kadme.test.util.VenueReviewChecks
java -cp out com.kadme.test.util.VenueReview examples/ordered.tsv
java -cp out com.kadme.test.util.VenueReview examples/crossed.tsv
```

The [ordered example](examples/ordered.tsv) passes. The [crossed example](examples/crossed.tsv) names walls A to C and D to B. Confirm the intended order against the original drawing. Automatically reordering corners could produce a different room.

| Exit | Meaning |
| --- | --- |
| 0 | Simple boundary. Check venue facts separately. |
| 1 | Review the geometry. The report names the first affected walls when available. |
| 2 | Check the input file, header, coordinates or vertex labels. |

Supply one UTF-8 tab-separated file per room. List corners in boundary order using the header in the samples. Room and vertex labels accept 1–64 ASCII letters, digits, underscores or hyphens. Each vertex label must be unique. An optional closing row can repeat the first label and coordinates. The importer accepts up to 128 corners and one plain decimal coordinate pair per row, with up to nine integer and six fractional digits per coordinate. Use a common coordinate system. The importer checks one ring without holes and reports exact intersections on the resulting double values. It applies no physical tolerance for survey errors.

## Original desktop study

Given a collection of line segments, what boundary best describes the area they occupy? This desktop exercise explores grouping by geometric relationships, ordering endpoints and stitching groups into a polygon.

![Original outline example](src/main/resources/images/Example%201.JPG)

## Can this boundary be drawn as a single room?

When a floor plan is imported, two crossed walls can turn a rectangle into a bow tie. The [room check](src/main/java/com/kadme/test/util/RoomOutline.java) reports the problem before the drawing is used. Supply the vertices in boundary order. The first vertex can be repeated once to close the ring.

```java
RoomOutline.Verdict result = RoomOutline.check(
    new Point(0, 0), new Point(3, 2), new Point(0, 2), new Point(3, 0));
// SELF_INTERSECTION
```

Adjacent edges may meet at one corner. Moving straight ahead along a wall is valid, while doubling back overlaps the previous edge. All other edge pairs must be disjoint, including their endpoints. The checker uses the original closed-segment predicate in both passes and needs O(n²) time for n vertices. It inspects one ordered ring without holes. A valid outline alone says nothing about dimensions, occupancy limits or accessibility.

The [fixtures](src/test/java/com/kadme/test/util/RoomOutlineChecks.java) include a concave room, a corner touching another wall, a crossed boundary and overlapping edges. The same shapes run at three coordinate scales in both directions and with every starting corner.

## Explore the code

- [Outline construction](src/main/java/com/kadme/test/service/impl/OutlineBuilderImpl.java) groups and orders lines. Every invocation starts with fresh working lists so a later build cannot append to an earlier polygon.
- [Closed-segment intersection](src/main/java/com/kadme/test/util/CheckIfIntersect.java) treats shared endpoints, overlapping segments and zero-length segments explicitly.
- [Regression cases](src/test/java/com/kadme/test/util/SegmentChecks.java) exercise seven configurations at three scales, reversing each segment and swapping the pair.

## Run the geometry checks

The headless checks need only a JDK. Run these commands from the repository root.

```sh
javac -d out src/main/java/com/kadme/test/model/Point.java src/main/java/com/kadme/test/util/CheckIfIntersect.java src/main/java/com/kadme/test/util/RoomOutline.java src/test/java/com/kadme/test/util/SegmentChecks.java src/test/java/com/kadme/test/util/RoomOutlineChecks.java
java -cp out com.kadme.test.util.SegmentChecks
java -cp out com.kadme.test.util.RoomOutlineChecks
```

The original desktop project targets Java 8. Maven runs the JUnit tests with `mvn test`. Drawing examples require a graphical environment. [Example two](src/main/resources/images/Example%202.JPG) · [Example three](src/main/resources/images/Example%203.JPG) · [Original sketch](src/main/resources/images/firstLineOfThoughts.jpg).

## What the example can establish

At extremely small scales a determinant can underflow to zero, causing disjoint parallel segments to look collinear. The intersection check trades speed for exact arithmetic on the finite double coordinates it receives. It cannot restore precision lost before those coordinates reached the predicate.

The original objective was a minimum-area polygon. The outline builder uses a heuristic. Global optimality, containment for arbitrary inputs and robustness of the separate intersection-point calculation remain open questions.
