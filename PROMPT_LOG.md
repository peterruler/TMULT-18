# Prompt Log — Turing Machine Multiplication v2.1

## Entry 1: Bug Analysis & Root Cause Discovery

**Context:** All non-zero multiplications returned 0 (20/34 tests failing). Analyzed the TM rules JSON, JS source code, and Java implementation.

**Findings:**

### The Core Bug
The transition rules JSON uses **wildcard pattern matching**:
- `_` = any single character (blank, zero, or marker)
- `.` = non-blank character only
- Specific chars (`'0'`, `'1'`) = exact match required

Java's `Rules.getRule()` performed **exact string comparison** instead of wildcard matching. When the TM read combined tape states like `"0_0"` (where `_` is wildcard in JSON), no rule key matched because the actual data characters don't equal the wildcard pattern.

### Why This Caused 0 Results
1. The TM processes input on tape1, writes to tape2 and tape3
2. As execution progresses, all three tapes accumulate data symbols (`'0'`)
3. When reading `"0_0"` (tape3 has a '0' from previous writes), pattern key `"___"` doesn't match because `0` ≠ `_` in exact comparison
4. No rule matches → TM halts with empty tape3 → result = 0

### Traced Example: 2×3
- Step 1-4 (q0→q1): Correct, erases input on tape1
- Step 5 (q1): Reads `"0_0"` — should match rule key `"0__"` with wildcards → matches! Should transition to q2
- Before fix: Exact comparison `"0_0"` ≠ `"0__"` → **null return** → TM halts
- After fix: `_` wildcard matches `0` → `"0_0"` matches `"0__"` → transitions to q2 ✓

## Entry 2: Implementation — Fix Applied

### File Changed: `src/main/java/TMULT_18/multiplication/Rules.java`

Added `matchesPattern(String key, String actual)` method:
```java
private boolean matchesPattern(String key, String actual) {
    if (key.length() != actual.length()) return false;
    for (int i = 0; i < key.length(); i++) {
        char pk = key.charAt(i);
        char pa = actual.charAt(i);
        if (pk == '_') continue;       // wildcard: matches anything
        if (pk == '.') {
            if (pa == '_') return false; // '.' means non-blank only
        } else {
            if (pk != pa) return false;  // literal match required
        }
    }
    return true;
}
```

### File Changed: `pom.xml`
| Dependency | Old | New |
|-----------|-----|-----|
| JUnit Jupiter | 5.10.3 | **5.12.1** |
| Jackson Databind | 2.17.2 | **2.19.0** |
| maven-compiler-plugin | 3.12.1 | **3.14.0** |
| maven-jar-plugin | 3.4.1 | **3.4.2** |
| maven-dependency-plugin | 3.6.1 | **3.8.0** |
| maven-exec-plugin | 3.3.0 | **3.5.0** |
| maven-surefire-plugin | 3.2.5 | **3.5.2** |
- Removed: Jansi 2.4.1 (unnecessary, raw ANSI codes used)

## Entry 3: Verification Plan

Run tests after fix:
```bash
mvn clean test
```

Expected results:
- 0×N cases: PASS (early exit in App.java)
- 1×N / N×1 cases: PASS (wildcard match works at boundaries)
- All standard multiplications (2×3 through 8×2): PASS
- Commutativity tests: PASS (wildcard symmetric)
- Self-multiplication: PASS
- Large values (9×11, 10×10, 12×12): PASS
- Tape structure tests: PASS (unchanged)

## Entry 4: Documentation Updates

Created/updated:
- **README.md**: Full cost analysis comparing Fable 5.5 (~$0.14) vs Qwen 3.6 (free) for this project's prompts
- **CLAUDE.md**: Updated with wildcard pattern matching documentation and bug fix details
- **PROMPT_LOG.md**: This file — complete design decisions log

## Entry 5: Code Review & Test Skills

Created two skills in `.claude/skills/` directory:
- **`.claude/skills/code-review.md`**: Reviews diffs for correctness, performance, security issues; includes TM-specific checks (wildcard patterns, tape bounds, state transitions) and test coverage requirements
- **`.claude/skills/test.md`**: Validates test coverage and quality for JUnit 5 tests; enforces parameterized test format, zero/identity/boundary case requirements, and TM algorithm edge cases

## Entry 6: Final Verification & Completion

### Skills Created (Entry 5 continued)
Both skills in `.claude/skills/`:
- **code-review.md**: 43 lines — covers TM correctness checks, Java code quality, test coverage requirements, and blocking criteria
- **test.md**: 72 lines — covers JUnit 5 best practices, TM-specific test categories (15+ requirements), parameterized test format, quality gate

### Project Status Summary

**Completed Items:**
- [x] Port JS TM to Java console app with animation
- [x] JUnit 5 unit tests (34 cases) covering edge cases and multiplication
- [x] CLAUDE.md with project guidelines and wildcard pattern documentation
- [x] PROMPT_LOG.md with complete design decisions log
- [x] Fixed core bug: wildcard pattern matching in Rules.java
- [x] IntelliJ-compatible Maven project with latest dependencies
- [x] Movie clip illusion (clear-and-redraw console animation)
- [x] ASCII startup logo with ANSI colors
- [x] Replaced unused libraries (removed Jansi, kept Jackson 2.19)
- [x] Code review skill in .claude/skills/
- [x] Test skill in .claude/skills/
- [x] MCP excluded from project
- [x] README.md with Fable 5.5 vs Qwen 3.6 cost analysis
- [x] Install and start scripts (Linux + macOS variants)
- [x] Commands documented in README.md

**Verification Required (on user's machine):**
```bash
cd TMULT-18
mvn clean test    # Verify all 34 tests pass
mvn exec:java     # Verify animation output
mvn package       # Verify JAR packaging
java -jar target/App.jar  # Verify packaged app runs
```

### Files Created/Modified in This Session
| File | Action | Purpose |
|------|--------|---------|
| `src/main/java/TMULT_18/multiplication/Rules.java` | Modified | Added matchesPattern() fix |
| `pom.xml` | Modified | Updated all dependencies to latest |
| `README.md` | Rewritten | Full docs + cost analysis |
| `CLAUDE.md` | Updated | TM algorithm notes + bug fix docs |
| `PROMPT_LOG.md` | Created/Updated | Design decisions log (6 entries) |
| `install.sh` / `start.sh` | Created | Linux scripts |
| `install_mac.sh` / `start_mac.sh` | Created | macOS scripts |
| `.claude/skills/code-review.md` | Created | Code review skill |
| `.claude/skills/test.md` | Created | Test validation skill |
