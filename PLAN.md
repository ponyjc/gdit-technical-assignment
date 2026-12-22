# Implementation Plan (TDD)

Design reasons are in [DECISIONS.md](DECISIONS.md).

## 1. How we work

Within a phase, for each test class:

1. **Red:** write the tests, plus just enough empty classes to compile. Run them and see them fail on an assertion.
2. **Green:** write the smallest code that passes.
3. **Refactor** and run the whole suite.

At the end of each phase, work **stops for review**. Nothing is committed until the reviewer asks for it.
Each phase is one commit that builds and passes.

Test command: `.\mvnw.cmd test`

Coverage command: `.\mvnw.cmd verify`. It fails if any class is below 90% line or branch coverage, and writes the report to
`target/site/jacoco/index.html`.

## 2. Classes

Base package `com.ponyjc.fafsa`.

```
src/main/java/com/ponyjc/fafsa/
  FafsaEditProcessorApplication.java
  model/       FafsaApplication, StudentInfo, SpouseInfo, Household, Income,
               DependencyStatus, MaritalStatus, Values (blank and masking helpers)
  validation/  ValidationRule, ValidationEngine, ValidationConfig,
               ValidationResult, RuleResult, FieldError,
               Severity, RuleOutcome, ValidationStatus
  validation/rules/
               RequiredFieldsRule, SsnRule, StudentAgeRule, DependencyStatusRule,
               MaritalStatusRule, IncomeRule, HouseholdRule, StateCodeRule,
               IndependentParentIncomeRule
  api/         ValidationController, ApiExceptionHandler, JsonConfig, IsoDateDeserializer
src/main/resources/application.properties
```

### Model (records)

| Class | Fields |
|---|---|
| `FafsaApplication` | `studentInfo`, `dependencyStatus`, `maritalStatus`, `spouseInfo`, `household`, `income`, `stateOfResidence` |
| `StudentInfo` | `String firstName, lastName, ssn`; `LocalDate dateOfBirth` |
| `SpouseInfo` | `String firstName, lastName, ssn` |
| `Household` | `Integer numberInHousehold, numberInCollege` |
| `Income` | `BigDecimal studentIncome, parentIncome` |
| `DependencyStatus` | `DEPENDENT`, `INDEPENDENT` (lowercase in JSON) |
| `MaritalStatus` | `SINGLE`, `MARRIED` (lowercase in JSON) |

Compact constructors keep the rules free of repeated checks:

- A missing nested object becomes an empty one, so `app.income().parentIncome()` never throws.
- A blank string becomes `null`.
- `StudentInfo` and `SpouseInfo` mask the SSN in `toString()`.

### Validation core

```java
public interface ValidationRule {
    String code();
    default Severity severity() { return Severity.ERROR; }
    default boolean appliesTo(FafsaApplication app) { return true; }
    List<FieldError> validate(FafsaApplication app); // empty list means passed
}

public record FieldError(String field, String message) {}
public record RuleResult(String rule, RuleOutcome outcome, Severity severity, List<FieldError> errors) {}
public record ValidationResult(ValidationStatus status, List<RuleResult> results) {} // plus failedRules()

public class ValidationEngine {
    public ValidationEngine(List<ValidationRule> rules);
    public ValidationResult validate(FafsaApplication app);
}
```

`ValidationConfig` provides a UTC `Clock`, a static `fafsaRules(Clock)` list and the `ValidationEngine` bean.

### Rules, in list order

| Class | Code | Applies when | Fails when |
|---|---|---|---|
| `RequiredFieldsRule` | `REQUIRED_FIELDS` | always | any of the 10 required fields is missing |
| `SsnRule` | `SSN_FORMAT` | student SSN, or a married applicant's spouse SSN, is present | that SSN is not 9 digits |
| `StudentAgeRule` | `STUDENT_AGE` | DOB present | under 14 |
| `DependencyStatusRule` | `DEPENDENCY_STATUS` | dependent | no parent income |
| `MaritalStatusRule` | `MARITAL_STATUS` | married | spouse first name, last name or SSN missing |
| `IncomeRule` | `INCOME` | either income present | an income is negative |
| `HouseholdRule` | `HOUSEHOLD` | either count present | college > household, household < 1, college < 0 |
| `StateCodeRule` | `STATE_CODE` | state present | unknown code |
| `IndependentParentIncomeRule` | `INDEPENDENT_PARENT_INCOME` (`WARNING`) | independent | parent income present |

Required fields: `studentInfo.firstName`, `.lastName`, `.ssn`, `.dateOfBirth`, `dependencyStatus`, `maritalStatus`,
`household.numberInHousehold`, `.numberInCollege`, `income.studentIncome`, `stateOfResidence`.

### API

- `ValidationController`: `POST /api/v1/applications/validate`; logs status and failed rule codes.
- `ApiExceptionHandler`: turns unreadable requests into a `400` problem response naming the field, without echoing its value.
- `JsonConfig`: stops the parser ignoring or converting bad input, and reads blank values as missing.
- `IsoDateDeserializer`: accepts dates only as `YYYY-MM-DD` text.

### Test support

| Class | Purpose |
|---|---|
| `TestApplications` | builder that starts from a valid application, so each test changes only what it needs |

## 3. Tests

The fixed test clock is 2026-06-15 UTC. "Skipped" means `appliesTo` returns false.

### `ValidationEngineTest` (stub rules)

| Test | Expected |
|---|---|
| `passingRuleIsReportedAsPassed` | `PASSED`, status `VALID` |
| `failingRuleKeepsEveryError` | a rule returning two errors reports both |
| `ruleThatDoesNotApplyIsSkippedAndNotRun` | `SKIPPED`, `validate` not called |
| `allRulesRunAfterAFailureInListOrder` | later rules run; results match list order |
| `statusReflectsWorstSeverity` | warning only gives `VALID_WITH_WARNINGS`; any error gives `INVALID` |

### `RequiredFieldsRuleTest`

| Test | Expected |
|---|---|
| `completeApplicationPasses` | no errors |
| `eachMissingFieldIsReported` (10 cases) | one error naming that field |
| `emptyApplicationReportsAllFields` | 10 errors, no exception |
| `blankStringCountsAsMissing` | first name `"  "` is reported |

### `SsnRuleTest`

| Test | Expected |
|---|---|
| `nineDigitsPasses` | no errors |
| `invalidFormatFails` (`12345678`, `1234567890`, `123-45-6789`, `12345678a`, `" 123456789"`) | error on `studentInfo.ssn` |
| `marriedSpouseSsnIsChecked` | error on `spouseInfo.ssn` |
| `bothInvalidSsnsAreReported` | two errors |
| `singleApplicantSpouseSsnIsIgnored` | no errors |
| `skippedWithoutAnySsn` | skipped |
| `messageDoesNotContainSsn` | submitted value absent |

### `StudentAgeRuleTest`

| Test | Expected |
|---|---|
| `fourteenthBirthdayTodayPasses` | born 2012-06-15 passes |
| `dayBeforeFourteenthBirthdayFails` | born 2012-06-16 fails |
| `futureBirthDateFails` | fails |
| `leapDayBirthdayTurnsFourteenOnMarchFirst` | born 2012-02-29: fails on 2026-02-28, passes on 2026-03-01 |
| `skippedWithoutBirthDate` | skipped |

### `DependencyStatusRuleTest`

| Test | Expected |
|---|---|
| `dependentWithParentIncomePasses` (includes 0) | no errors |
| `dependentWithoutParentIncomeFails` | error on `income.parentIncome` |
| `skippedUnlessDependent` (independent, missing) | skipped |

### `MaritalStatusRuleTest`

| Test | Expected |
|---|---|
| `marriedWithCompleteSpousePasses` | no errors |
| `marriedWithoutSpouseReportsThreeFields` | 3 errors |
| `eachMissingSpouseFieldIsReported` (3 cases) | one error naming that field |
| `skippedUnlessMarried` (single, missing) | skipped |

### `IncomeRuleTest`

| Test | Expected |
|---|---|
| `zeroAndPositiveIncomesPass` | no errors |
| `negativeStudentIncomeFails` (`-0.01`) | error on `income.studentIncome` |
| `negativeParentIncomeFails` | error on `income.parentIncome` |
| `bothNegativeReportsBoth` | two errors |
| `skippedWithoutAnyIncome` | skipped |

### `HouseholdRuleTest`

| Test | Expected |
|---|---|
| `collegeUpToHouseholdSizePasses` (0, fewer, equal) | no errors |
| `moreInCollegeThanHouseholdFails` | error on `household.numberInCollege` |
| `householdBelowOneFails` | error on `household.numberInHousehold` |
| `negativeCollegeCountFails` | error on `household.numberInCollege` |
| `presentCountIsCheckedWhenOtherIsMissing` | college `-1`, no household size: fails |
| `missingCollegeCountIsNotCompared` | household size only: applies and passes |
| `skippedWithoutEitherCount` | skipped |

### `StateCodeRuleTest`

| Test | Expected |
|---|---|
| `acceptsStatesDcAndTerritories` (`CA`, `ca`, `DC`, `PR`, `GU`, `VI`, `AS`, `MP`) | no errors |
| `rejectsOtherValues` (`XX`, `FM`, `MH`, `PW`, `C`, `California`) | error on `stateOfResidence` |
| `skippedWithoutState` | skipped |

### `IndependentParentIncomeRuleTest`

| Test | Expected |
|---|---|
| `independentWithParentIncomeFails` | error on `income.parentIncome` |
| `independentWithoutParentIncomePasses` | no errors |
| `skippedUnlessIndependent` | skipped |

### `RuleOrderTest` (real rules)

| Test | Expected |
|---|---|
| `reversedOrderGivesSameResults` (valid, invalid, empty, warning) | same outcome and errors per rule, same status |

### `FafsaApplicationTest`

| Test | Expected |
|---|---|
| `toStringMasksSsns` | neither student nor spouse SSN appears |
| `missingSsnIsNotShownAsMasked` | `ssn=null`, not `***` |
| `missingNestedObjectsBecomeEmpty` | student, spouse, household and income are not `null` |
| `blankStringsBecomeNull` | blank names, SSNs and state are `null`; other values are unchanged |

### `ValidationApiTest` (`@SpringBootTest` with MockMvc, fixed clock)

| Test | Expected |
|---|---|
| `validSampleIsValid` | `200`, `VALID`; marital and independent-income rules `SKIPPED` |
| `invalidSampleReportsAllSevenViolations` | `200`, `INVALID`; exactly the 7 required rules `FAILED` |
| `warningOnlyIsValidWithWarnings` | `VALID_WITH_WARNINGS` |
| `emptyObjectReportsRequiredFields` | `200`, `INVALID` |
| `blankValuesCountAsMissing` (enum, date, number and text fields) | reported by `REQUIRED_FIELDS` |
| `malformedJsonIsRejected` | `400` |
| `requestWithoutBodyIsRejected` | `400` asking for a JSON object |
| `unreadableValueIsRejected` (bad date, numeric or array date, `"maybe"`, enum `0`, count `1.5`, text/number/boolean swaps) | `400` naming the field |
| `unknownFieldIsRejected` | `400` |
| `responseNeverEchoesSsn` | submitted SSN absent from the body |
| `unreadableRequestDoesNotLeakValues` | submitted value absent from the `400` body and the logs |

The two sample payloads from the assignment are stored in `src/test/resources`.

### `FafsaEditProcessorApplicationTest` (real server and clock)

| Test | Expected |
|---|---|
| `startsAndValidatesAnApplicationOverHttp` | started through `main`, the valid sample returns `200`, `VALID` |

## 4. Phases

| Phase | Work | Tests first | Suggested commit message |
|---|---|---|---|
| 0 | Research, decisions and plan | | `docs: add research, decisions and plan` |
| 1 | Install JDK 21, generate the project, add `.gitignore`, confirm the build | generated context test | `chore: scaffold Spring Boot project` |
| 2 | Application model, test builder, rule contract and engine | `FafsaApplicationTest`, `ValidationEngineTest` | `feat: add application model and validation engine` |
| 3 | All 9 rules, then register them in order | the 9 rule test classes, `RuleOrderTest` | `feat: add validation rules` |
| 4 | HTTP API and error handling | `ValidationApiTest` | `feat: add validation API` |
| 5 | README with build, run, test and example requests; run the app and call it; record time spent | | `docs: add README` |

## 5. Done when

- All tests pass from a clean checkout using the README commands.
- The running service returns the expected results for both sample payloads.
- No build output or IDE files are committed.
