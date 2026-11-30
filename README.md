# Advent of Code Polyglot

## Kotlin

Use JDK 21. Open `kotlin/pom.xml` as a Maven project in IntelliJ IDEA and select JDK 21 as the Project SDK.

The JUnit classes in `kotlin/src/test/kotlin` are puzzle runners. Run the class or method for the year and day you want from IntelliJ, or use the Maven Wrapper from the terminal:

```sh
cd kotlin
./mvnw -Dtest=com.ctl.aoc.kotlin.y2025.Day1Test#solve1 test
```

Use `mvnw.cmd` on Windows. If a Kotlin `internal` method does not match by name, quote the selector and add a wildcard after the method name, for example `-Dtest="com.ctl.aoc.kotlin.y2018.Day14Test#testSolve1*"`. To compile the solutions and runners without executing them, run `./mvnw test-compile`.

Put personal puzzle inputs in `kotlin/src/main/resources/yYEAR/dayDAY.txt`, for example `kotlin/src/main/resources/y2025/day1.txt`. Runners that download missing inputs use the `session` property in `kotlin/src/main/resources/secret.properties`. Both the input directories and the credentials file are ignored by Git.
