# Outline builder · computational geometry in Java

Given a collection of line segments, what boundary best describes the area they occupy? This desktop exercise explores grouping by geometric relationships, ordering endpoints and stitching groups into a polygon.

![Original outline example](src/main/resources/images/Example%201.JPG)

## Explore the code

- [Outline construction](src/main/java/com/kadme/test/service/impl/OutlineBuilderImpl.java) groups and orders lines. Every invocation starts with fresh working lists so a later build cannot append to an earlier polygon.
- [Closed-segment intersection](src/main/java/com/kadme/test/util/CheckIfIntersect.java) treats shared endpoints, overlapping segments and zero-length segments explicitly.
- [Regression cases](src/test/java/com/kadme/test/util/SegmentChecks.java) exercise seven configurations at three scales, reversing each segment and swapping the pair.

## Run the geometry checks

The core predicate needs only a JDK. From the repository root, run the following two commands.

```sh
javac -d out src/main/java/com/kadme/test/model/Point.java src/main/java/com/kadme/test/util/CheckIfIntersect.java src/test/java/com/kadme/test/util/SegmentChecks.java
java -cp out com.kadme.test.util.SegmentChecks
```

The original desktop project targets Java 8. Maven runs the JUnit tests with `mvn test`. Drawing examples require a graphical environment. [Example two](src/main/resources/images/Example%202.JPG) · [Example three](src/main/resources/images/Example%203.JPG) · [Original sketch](src/main/resources/images/firstLineOfThoughts.jpg).

## What the example can establish

At extremely small scales a determinant can underflow to zero, causing disjoint parallel segments to look collinear. The intersection check trades speed for exact arithmetic on the finite double coordinates it receives. It cannot restore precision lost before those coordinates reached the predicate.

The original objective was a minimum-area polygon. The outline builder uses a heuristic. Global optimality, containment for arbitrary inputs and robustness of the separate intersection-point calculation remain open questions.
