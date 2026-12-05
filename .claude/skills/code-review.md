# Code Review Skill — TMULT-18 Turing Machine Multiplication

## Purpose
Review code changes for this project before committing, focusing on correctness of the TM algorithm and test quality.

## What to Check

### Turing Machine Correctness
1. **Rule patterns**: Verify wildcard semantics (`_` = any char, `.` = non-blank) in all transition rules
2. **Tape bounds**: Check head position stays within 0..MAX_SIZE_TAPE (1000)
3. **State transitions**: Ensure every reachable state has a matching rule for valid inputs
4. **Result accuracy**: Trace key cases (0×N, 1×N, N×M, large values) to verify correct output

### Java Code Quality
5. **Null safety**: All JsonNode lookups must be null-guards before field access
6. **Tape integrity**: No index out of bounds on Tape content array
7. **Resource management**: InputStreams from classpath resources properly closed in try-with-resources

### Test Coverage Requirements
8. **Zero cases**: 0×0, 0×N, N×0 must pass
9. **Identity**: 1×N and N×1 must pass
10. **Commutativity**: a×b == b×a for at least 3 pairs
11. **Self-multiplication**: At least n² for 3 values of n ≥ 2
12. **Large values**: Test cases near the tape boundary (e.g., 400×400)

### TM-specific Edge Cases
13. **Tape overflow**: Verify behavior when multiplicands exceed tape capacity
14. **Boundary state**: Check transition at exactly q3 → q1 (return to scan loop)
15. **First rule match**: In q0, ensure `"___"` only fires as fallback after specific rules fail

## Review Process
1. Identify changed files and their role (core logic / tests / config / docs)
2. Trace the TM algorithm through at least one multiplication case for any core logic changes
3. Verify wildcard pattern matching in `Rules.java` if rules are modified
4. Run all JUnit 5 tests: `mvn test`
5. Check surefire reports for any failures

## When to Block Commit
- Any failed TM multiplication test (result != expected)
- Missing null guard on rule lookup result
- Tape head position can go outside [0, 999]
- Rule patterns would match incorrectly due to wildcard conflicts
