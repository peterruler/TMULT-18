# Test Skill — TMULT-18 Turing Machine Multiplication

## Purpose
Validate test code quality and coverage for changes to the Turing Machine multiplication project. Use when reviewing or writing test files in `src/test/java/TMULT_18/peterruler/`.

## Test Requirements

### JUnit 5 Best Practices
1. **ParameterizedTest**: Prefer `@ParameterizedTest` with `@CsvSource` over individual `@Test` methods for related cases
2. **Assertions**: Use specific messages in assertions: `assertEquals(expected, actual, "msg")`
3. **No magic numbers**: Extract test constants (tape sizes, state names) to class-level static finals
4. **Naming convention**: Test method names describe the case: `testMultiplication_zeroCases`, `testCommutativity_pairs`

### TM-Specific Test Coverage Requirements

#### Must-Have Categories
15. **Zero product cases**: 0×0, 0×N (multiple N), N×0 (multiple N) — at least 4 cases
16. **Identity element**: 1×1, 1×N (3+ values), N×1 (3+ values) — at least 7 cases total
17. **Standard multiplications**: At least 2 cases per multiplicand value (2-9 × 2-9) — aim for 6+ pairs
18. **Commutativity**: Verify a×b == b×a for at least 3 distinct pairs including different digit counts
19. **Self-multipulation**: Test n² for at least 3 values of n (2, 5, 8 minimum)
20. **Boundary/large cases**: At least 2 tests with large multiplicands near tape limits (~400+)
21. **Tape state verification**: Tests that verify Tape content after initialization (divider position, zero counts)

#### TM Algorithm-Specific Tests
22. **Rules.java pattern matching**: Test wildcard patterns (`_`, `.`) against all symbol combinations
23. **Empty tape behavior**: What happens when tapes are initialized and immediately halted
24. **Tape overflow edge case**: Multiplicands that fill the tape (1000 zeros)

### ParameterizedTest Format
```java
@ParameterizedTest(name = "multiplication({0}×{1}) should be {2}")
@CsvSource({
    "0, 0, 0",
    "3, 7, 21",
    "8, 9, 72"
})
void testMultiplication(int a, int b, int expected) { ... }
```

### Test Organization
- **MultiplicationTest.java**: All multiplication logic tests (primary test file)
- **TapeTest.java** (future): Tape class unit tests in isolation
- **RulesTest.java** (future): Rule pattern matching unit tests in isolation
- **TMHelper.java**: Test helper — should mirror production code structure exactly

### Assertions Checklist
25. `assertEquals(expectedCount, resultCount)` for TM result validation
26. `assertNotEquals(0, result)` for non-trivial multiplication cases
27. `assertTrue(result == a * b)` for mathematical correctness
28. `assertEquals(expectedTape1, tape1Content)` for tape state verification

### Common Mistakes to Avoid
29. **Never use exact integer comparison with floating point** — multiplications always return int here
30. **Don't hardcode TM states** — reference state names via production constants or rules JSON
31. **No sleeps in tests** — TM execution is synchronous and deterministic, no timing needed
32. **Don't skip edge cases** — zero and identity must be tested separately from bulk parameterized cases

## Test Execution Commands
```bash
# Run all tests
mvn test

# Run specific class
mvn test -Dtest=TMULT_18.peterruler.MultiplicationTest

# Run single method
mvn test -Dtest=MultiplicationTest#testMultiplication

# Verbose output
mvn test -Dsurefire.useFile=false
```

## Quality Gate — Tests Must NOT:
- Depend on file system, network, or external services
- Have flaky timing dependencies
- Print to stdout/stderr (use assertions, not print statements)
- Skip without `@Disabled` annotation with documented reason
- Test more than one logical scenario per test method
