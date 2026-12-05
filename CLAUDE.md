# Project Guidelines — Turing Machine Multiplication (v2.2)

## Tech Stack
- **Language:** Java 1.8+ (source/target compatibility)
- **Build:** Maven 3.6+ / latest stable
- **IDE:** IntelliJ IDEA (import `pom.xml` as Maven project)
- **Testing:** JUnit Jupiter 5.12.x
- **JSON:** Jackson Databind 2.19.x

## Code Style
- Package: `TMULT_18.multiplication` for production, `TMULT_18.peterruler` for tests
- Class names: PascalCase; Methods/fields: camelCase
- Indentation: 4 spaces (Java standard)
- Never use legacy JUnit 3 (`junit.framework.TestCase`) — always JUnit Jupiter
- Null safety: always check for null JsonNode before field access
- No magic numbers: extract constants like `MAX_SIZE_TAPE` to class-level final

## TM Algorithm Notes
- Three tapes, unary input on tape 1: `0^a 1 0^b` (head starts on the first cell, tape cells default to `_` blank)
- Transition rules: `src/main/resources/rules/rules_multiplication.json`; states q0–q3, q5, final state `q4`
- Algorithm: for each `0` of `a` (marked `x` on tape 1, counted on tape 2), copy the `b` zeros as `0`s onto tape 3, then return left to the last marker
- Result = count of `"0"` characters on tape 3 after reaching `q4` (`Machine.getResult()`)
- `a = 0` halts immediately in `q4`; `b = 0` just walks back, result 0
- `Machine` (step engine) is shared by `App` and the tests — do not duplicate the run loop
- `Rules.getRule()` matches patterns, first match wins (order in JSON matters):
  - `_` matches ANY single character (including blank)
  - `.` matches only NON-BLANK characters
  - other chars (`0`, `1`, `x`) match exactly
- **Always** guard rule lookups: `getRule` can return null (machine becomes "stuck")
- Tape is 1000 cells, start at the middle; overflow in `init` returns false, during run throws `ArrayIndexOutOfBoundsException`

## UI (View / App)
- Modes: step (Enter per step, `q` aborts) and run (animated, slow for first 60 steps then fast)
- `View.renderFrame` redraws in place (ANSI cursor home + erase line), highlights head cell and rewritten cells, shows 15 cells either side of the head, relative head position, state, step counter and result

## Build & Test Commands
```bash
# Build and run tests
mvn clean verify

# Run only tests
mvn test

# Run the application
mvn exec:java  # or ./start.sh

# Package as executable JAR
mvn package
java -jar target/App.jar
```

## IDE Setup (IntelliJ)
1. Open IntelliJ → `File → Open` → select `pom.xml` in the project root
2. Wait for Maven import to complete (check `Maven` tool window)
3. Run via: `App.java → right-click → Run 'App.main()'`

## Bug Fix History
- **v2.1:** `Rules.getRule()` switched from exact lookup to wildcard pattern matching
- **v2.2:** every product came out as 0 (e.g. 2×4). Causes: `Tape.init` left the head on a blank cell, and the rules JSON did not implement a working multiplication. Fixed `init` (head on first input cell), rewrote the rules, added `Machine`, added `Uebung07ExamplesTest` (2·4, 13·17, 1·27, 23·0 from `_project/uebung_07.pdf`)

## Dependency Notes
- **Removed:** Jansi (unnecessary — raw ANSI codes used instead)
- **Updated:** All plugins to latest stable versions
- **JUnit 5.12** and **Jackson 2.19** are the latest compatible versions
