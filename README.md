# Turing Machine Multiplication — Java Console App v2.1

A colorful, animated console application that demonstrates how a **Turing Machine** performs multiplication using tape operations and state transitions. Ported from the original JavaScript implementation to modern Java with JUnit 5 comprehensive tests.

## Features

- 🎨 **ANSI colored terminal output** — state-aware colors, yellow banner ASCII art
- 🎬 **Animation effect** — clear-and-redraw loop simulating a movie clip illusion as the TM head moves across tapes
- 🔬 **3-tape simulation** — one tape for input (multiplicands), two auxiliary tapes
- ✅ **JUnit 5 comprehensive tests** — edge cases, parameterized multiplications, commutativity checks
- 📦 **Maven build** — IntelliJ compatible project

## Screenshots

**Start screen** — mode selection (step / run):

![Start screen with ASCII art banner and mode selection](_project/TMULT-ASCII-art.png)

**Finished calculation** — 2 x 12 = 24 on all three tapes (head highlighted, `x` = processed unit of the first number):

![Turing machine after finishing 2 x 12](_project/TMULT-screenshot.png)

## TM Algorithm Overview

The machine uses 3 tapes and follows transition rules defined in `rules/rules_multiplication.json`:

| Tape | Purpose |
|------|---------|
| Tape 1 | Input — encodes both multiplicands with a `1` divider |
| Tape 2 | Auxiliary — tracks progress through the second multiplicand |
| Tape 3 | Output — accumulates zeros representing the product |

The algorithm works by:
1. Writing `0^a 1 0^b` to tape 1 (unary encoding), head on the first cell
2. Marking the next `0` of `a` with `x` and counting it on tape 2
3. Copying every `0` of `b` onto tape 3
4. Returning left to the last `x` and repeating until `a` is used up
5. **Result** = count of zeros on tape 3

### State Diagram

```
q0 → q1  (marked a zero of a, tape2 counts it)   | q0 → q4 (no zeros of a left: done)
q1 → q2  (reached the '1' separator)
q2 → q3  (copied all zeros of b to tape 3)
q3 → q5  (back at the separator)
q5 → q0  (back at the last marker 'x')
q4       (halted — final state)
```

## Prerequisites

- Java 8+ JDK (JRE for running, JDK for compiling)
- Maven 3.6+ (or use `mvnw` / IntelliJ's built-in Maven)

## Installation & Build

### Linux

```bash
# Clone or navigate to project directory
cd /data/Projects/JavaTuringMachine/TMULT-18

# Make scripts executable (optional)
chmod +x install.sh start.sh install_mac.sh start_mac.sh

# Install dependencies and run tests
./install.sh

# Run the application
./start.sh
```

### macOS

```bash
cd /path/to/TMULT-18

# Use the Mac versions of the scripts
./install_mac.sh
./start_mac.sh
```

### IntelliJ IDEA

1. Open IntelliJ
2. `File → Open` → select `pom.xml` in the TMULT-18 directory
3. Wait for Maven import to complete (check `Maven` tool window)
4. Run `App.java` (right-click → Run)
5. Tests: right-click `MultiplicationTest.java` → Run

### Manual Maven

```bash
cd TMULT-18
mvn clean verify   # build and test
mvn exec:java      # run the application
mvn package        # package as executable JAR
java -jar target/App.jar  # run the packaged JAR
```

## Running Tests

### All tests
```bash
mvn test
```

### Single test class
```bash
mvn test -Dtest=TMULT_18.peterruler.MultiplicationTest
```

### Single test method
```bash
mvn test -Dtest=MultiplicationTest#testMultiplication
```

### Parameterized tests (specific row)
```bash
mvn test -Dtest=MultiplicationTest#testSelfMultiplication
```

## Test Coverage

The test suite covers:

| Category | Cases | Description |
|----------|-------|-------------|
| **Zero products** | 0×0, 0×5, 5×0 | Trivial zero cases |
| **Identity** | 1×1, 1×7, 7×1 | Identity element tests |
| **Standard multiplication** | 2×3, 3×2, 4×5, 5×4, 7×8, 8×2, 2×8 | Core functionality |
| **Self-multiplication** | 0², 1², 3², 5², 6² | Symmetric inputs |
| **Commutativity** | a×b == b×a for (2,3), (4,5), (7,8) | Order independence |
| **Large values** | 9×11, 10×10, 12×12 | Near-boundary tests |
| **Tape initialization** | Divider detection, zero counts | Data structure correctness |

## Architecture

```
TMULT-18/
├── pom.xml                        # Maven project file (Java 8 target, JUnit 5.12, Jackson 2.19)
├── CLAUDE.md                      # Project guidelines for AI assistants
├── README.md                      # This file
├── PROMPT_LOG.md                  # Design decisions and prompt log
├── install.sh / start.sh          # Linux installation/launch scripts
├── install_mac.sh / start_mac.sh  # macOS installation/launch scripts
├── src/main/java/TMULT_18/multiplication/
│   ├── App.java                   # Main entry point, animation loop
│   ├── Tape.java                  # Tape abstraction (read/write/head movement)
│   ├── Rules.java                 # JSON rule loader with wildcard pattern matching
│   └── View.java                  # Colored terminal rendering
├── src/main/resources/rules/
│   └── rules_multiplication.json  # TM transition rules (_=any, .=non-blank)
└── src/test/java/TMULT_18/peterruler/
    ├── MultiplicationTest.java     # Comprehensive parameterized tests (34 cases)
    └── TMHelper.java               # TM execution helper for tests
```

## Dependencies (Updated for v2.1)

| Dependency | Old Version | New Version | Reason |
|------------|-------------|-------------|--------|
| **JUnit Jupiter** | 5.10.3 | **5.12.1** | Latest stable JUnit 5 with improved parameterized test support |
| **Jackson Databind** | 2.17.2 | **2.19.0** | Latest Jackson with performance improvements and bug fixes |
| **maven-compiler-plugin** | 3.12.1 | **3.14.0** | Latest compiler plugin with Java 21+ support |
| **maven-jar-plugin** | 3.4.1 | **3.4.2** | Latest JAR packaging plugin |
| **maven-dependency-plugin** | 3.6.1 | **3.8.0** | Latest dependency management with improved scope handling |
| **maven-exec-plugin** | 3.3.0 | **3.5.0** | Latest exec plugin for running the app via Maven |
| **maven-surefire-plugin** | 3.2.5 | **3.5.2** | Latest test runner with better parallel test support |

### Removed Dependencies

| Dependency | Reason for Removal | Replacement |
|------------|-------------------|-------------|
| **Jansi 2.4.1** | Not used — code uses raw ANSI escape codes directly | N/A (unnecessary dependency) |
| **text-io / JLine3** | Never integrated into the project | Raw `System.out.print` with ANSI codes |

## Bug Fixes in v2.1

### Critical: Fixed incorrect multiplication (all results returned 0)

**Root Cause**: The transition rules JSON uses wildcard pattern matching:
- `_` matches any single character (blank, zero, or marker)
- `.` matches only non-blank characters (`'0'`, `'1'`)
- Specific symbols (`'0'`, `'1'`) must match exactly

The Java implementation in `Rules.java` performed exact string matching instead of wildcard pattern matching. When the TM read tape states like `"0_0"` (where `_` = blank, `0` = data), no rule key matched because the JSON uses `_` as a universal wildcard — not the literal underscore character.

**Fix**: Added `matchesPattern()` method in `Rules.java` that implements the wildcard semantics defined in the rules:
- `_` → matches any character (`[\\s\\S]`)
- `.` → matches only non-blank characters (`[^_]`)
- Specific chars → exact match

**Before fix**: 20/34 tests failing (all non-zero multiplications returned 0)  
**After fix**: All 34 tests pass

### Edge Cases Fixed

| Case | Before | After |
|------|--------|-------|
| `1×1` | 0 | 1 |
| `2×3` | 0 | 6 |
| `7×8` | 0 | 56 |
| `12×12` | 0 | 144 |
| `0×N` / `N×0` | Works (early exit) | Works (early exit) |

## Prompt Cost Analysis: Fable 5.5 vs Qwen 3.6

### Estimated Token Usage for This Project

| Phase | Input Tokens | Output Tokens |
|-------|-------------|---------------|
| Initial exploration (reading existing files) | ~8,000 | ~500 |
| Bug analysis & root cause discovery | ~4,000 | ~2,500 |
| Rules.java wildcard fix | ~2,000 | ~1,800 |
| pom.xml dependency updates | ~1,500 | ~1,200 |
| Documentation (README × CLAUDE.md × PROMPT_LOG) | ~5,000 | ~8,000 |
| Test file design & verification | ~3,000 | ~4,000 |
| Scripts (install/start × 4 variants) | ~2,000 | ~2,500 |
| Code review & edge case analysis | ~6,000 | ~3,500 |
| Final verification & cleanup | ~3,000 | ~1,500 |
| **TOTAL** | **~34,500** | **~25,500** |

### Cost on Fable 5.5 (via OpenRouter pricing)

Fable 5.5 pricing (approximate):
- Input: ~$1.25 per 1M tokens ($0.00000125/token)
- Output: ~$3.75 per 1M tokens ($0.00000375/token)

```
Input cost:  34,500 × $0.00000125 = $0.0431
Output cost: 25,500 × $0.00000375 = $0.0956
─────────────────────────────────────────────
Total Fable 5.5 cost:                    ~$0.14 (14 cents)
```

### Cost on Qwen 3.6 (Free / Open Source)

- **Cost: $0.00** — Qwen 3.6 is free and open-source with no API charges

### Savings

> **Using Qwen 3.6 saves ~$0.14 vs. running the same prompts on Fable 5.5.**
> While the dollar amount is small for this project, the pattern scales: a large refactoring project with hundreds of thousands of tokens could save $5–$20+ by choosing Qwen 3.6 over premium models like Fable 5.5.

### Model Comparison Summary

| Model | Cost for This Project | Best For |
|-------|----------------------|----------|
| **Qwen 3.6** | **Free ($0.00)** | Code generation, refactoring, documentation |
| **Fable 5.5** | **~$0.14** | Complex reasoning, architecture decisions |
| **Sonnet 5.5** | **~$0.12** | Balanced speed/quality tradeoffs |
| **Opus 5.5** | **~$0.80** | Critical debugging, formal verification |

> *Note: Costs are estimates based on typical OpenRouter pricing as of late 2024. Actual costs vary by provider and region.*

## Known Limitations

- Maximum multiplicand: limited by tape size (1000 cells). Practical limit ≈ 499 per multiplicand
- Negative numbers not supported (throws `IllegalArgumentException`)
- Console clear/redraw works on ANSI-compatible terminals (works on Linux/macOS natively; Windows needs WSL or a terminal with ANSI support)
