# Research: FAFSA Edit Rule Processor

Status: **approved**. Final decisions are in [DECISIONS.md](DECISIONS.md) and the build plan is in [PLAN.md](PLAN.md).

## 1. Goal and constraints

- An HTTP API accepts a FAFSA application, applies 7 required edit rules and returns the results.
- The response must show which rules passed or failed, how to fix failures, and an overall status.
- Rules will be added or changed during the year, and must be applied consistently.
- Time box is about 2 hours. Git history must be incremental.
- Design direction: a Laravel-style `ValidationRule` interface, one class per domain rule, and an explicit ordered list.

## 2. Findings

### Laravel custom rules

A [Laravel rule object](https://laravel.com/docs/12.x/validation#custom-validation-rules) implements `validate($attribute, $value, $fail)`.
It reports problems through the `$fail` callback. Rules that need other fields also implement `DataAwareRule`.

Most FAFSA edits depend on several fields, so our rules receive the whole application instead of one attribute.

### Spring's built-in validation

| Option | Fit |
|---|---|
| **Jakarta Bean Validation** (annotations, Hibernate Validator) | Good for single-field shape checks. Cross-field rules need class-level constraints. Evaluation order is [not defined by default](https://docs.hibernate.org/stable/validator/reference/en-US/html_single/#chapter-groups); `@GroupSequence` orders groups but stops after the first failing group. Returns violations only, not passed or skipped rules. |
| **Spring `Validator`** (`supports` + `validate(target, errors)`) | Programmatic, so order is ours. Has no rule ID, severity or per-rule outcome. |
| **Custom `ValidationRule`** | Explicit order, per-rule outcome and severity, conditional rules, easy unit tests. A small amount of code to own. |

**Proposal:** use the custom interface for all edits and do not add Bean Validation.
Annotations such as `@NotNull` on the request would reject it before the edits run, giving a second error format and an incomplete report.

## 3. Proposed design

```java
public interface ValidationRule {
    String code();                                   // e.g. "SSN_FORMAT"

    default Severity severity() { return Severity.ERROR; }

    default boolean appliesTo(FafsaApplication app) { return true; }

    List<FieldError> validate(FafsaApplication app); // empty list means passed
}
```

The list is assigned in one place, and list order is execution and report order (see section 4):

```java
@Bean
ValidationEngine validationEngine(Clock clock) {
    return new ValidationEngine(List.of(
        new RequiredFieldsRule(),
        new SsnRule(),
        new StudentAgeRule(clock),
        new DependencyStatusRule(),
        new MaritalStatusRule(),
        new IncomeRule(),
        new HouseholdRule(),
        new StateCodeRule(),
        new IndependentParentIncomeRule()
    ));
}
```

The engine runs every rule and records `PASSED`, `FAILED` or `SKIPPED` (`appliesTo` returned false).

### Rules

| Rule | Applies when | Fails when |
|---|---|---|
| `RequiredFieldsRule` (added) | always | name, SSN, DOB, dependency status, marital status, household counts, student income or state is missing |
| `SsnRule` | an SSN is present | student SSN, or spouse SSN if married, is not exactly 9 digits |
| `StudentAgeRule` | DOB is present | age today is under 14 |
| `DependencyStatusRule` | dependent | parent income is missing |
| `MaritalStatusRule` | married | spouse first name, last name or SSN is missing |
| `IncomeRule` | any income is present | any income is negative |
| `HouseholdRule` | either count is present | college count exceeds household, household < 1, or college < 0 |
| `StateCodeRule` | state is present | not one of the 50 states, DC, PR, GU, VI, AS or MP |
| `IndependentParentIncomeRule` (added, `WARNING`) | independent | parent income is supplied; it is not used |

### API

`POST /api/v1/applications/validate`, using the request shape from the assignment samples.
Spouse data is `spouseInfo: { firstName, lastName, ssn }`.

- `200` whenever the edits ran, whether the application is valid or not.
- `400` for malformed JSON or unparseable values (bad date, unknown enum, fractional household count).

```json
{
  "status": "INVALID",
  "results": [
    {
      "rule": "STATE_CODE",
      "outcome": "FAILED",
      "severity": "ERROR",
      "errors": [
        { "field": "stateOfResidence", "message": "Enter a valid two-letter US state code, such as CA." }
      ]
    },
    { "rule": "MARITAL_STATUS", "outcome": "SKIPPED", "severity": "ERROR", "errors": [] }
  ]
}
```

## 4. Does rule order matter?

**Finding: not for the outcome.** Order only changes the sequence of results in the response.

Order would matter if a rule changed the application, read another rule's result, or stopped later rules.
None of the planned rules does any of these:

| Rule | Reads | Needs another rule to run first |
|---|---|---|
| `RequiredFieldsRule` | required fields | No |
| `SsnRule` | student SSN, spouse SSN, marital status | No |
| `StudentAgeRule` | DOB, clock | No |
| `DependencyStatusRule` | dependency status, parent income | No |
| `MaritalStatusRule` | marital status, spouse info | No |
| `IncomeRule` | student and parent income | No |
| `HouseholdRule` | both household counts | No |
| `StateCodeRule` | state | No |
| `IndependentParentIncomeRule` | dependency status, parent income | No |

- Some rules read the same fields but check different things. A missing spouse SSN fails `MaritalStatusRule`; a badly formatted one fails `SsnRule`.
- `appliesTo` looks only at application data, so skipping does not depend on `RequiredFieldsRule` having run.
- Blank strings count as missing in every rule.
- The assignment requires dependencies between *fields*, not between rules. Its invalid sample expects all violations together.

**Proposal:** keep the ordered list for a predictable response, and add no stop or `bail` feature.
An engine test will reverse the list and assert the same per-rule outcomes and status, so a hidden dependency would be caught.

Order would start to matter if we added input normalization, or an expensive check (such as an external SSN lookup) that should run only after a cheap one passes. We would design for that then.

## 5. Decision log

| # | Topic | Proposal | Alternatives | Status |
|---|---|---|---|---|
| D1 | Validation framework | Custom `ValidationRule` | Bean Validation, Spring `Validator` | **Approved** |
| D2 | Rule representation | Java classes; changes ship by deploy | YAML + SpEL, database, Drools | **Approved** |
| D3 | Registration | Explicit ordered `List` | `@Component` + `@Order` scanning | **Approved** |
| D4 | Order and failure handling | Order affects reporting only; run every rule | Laravel-style `bail` per rule | **Approved** |
| D5 | Missing data | `RequiredFieldsRule` reports it; dependent rules skip | Each rule checks its own presence | **Approved** |
| D6 | Rule signature | Return `List<FieldError>`; empty means passed | `fail.on(field, message)` callback, `boolean`, `RuleOutcome` | **Approved** (changed from the callback during phase 2 review) |
| D7 | Severity | `ERROR` and `WARNING`, with one warning rule | Add `INFO` | **Approved** |
| D8 | Status | `INVALID`, `VALID_WITH_WARNINGS`, `VALID` | Valid/invalid only | **Approved** |
| D9 | Java | Java 21, installed with winget | Java 25, Docker build | **Approved** |
| D10 | Framework and build | Spring Boot 4.2.1, Maven wrapper | Gradle | **Approved** |
| D11 | Territories | Accept PR, GU, VI, AS, MP | 50 states and DC only | **Approved** |

## 6. Assumptions

- SSNs are 9 digits with no hyphens. SSA area and group number rules are not checked.
- Age is measured on the date of validation using an injected `Clock`, so tests are deterministic.
- State codes are case-insensitive. Freely associated states (FM, MH, PW) are rejected.
- Rules are independent and read-only, so they cannot override each other. Any `ERROR` makes the application invalid.
- Dependency status is taken as given. Real FAFSA treats married students as independent, but that is not one of the 7 edits.
- No persistence, authentication or UI.

## 7. Non-functional notes

- **Performance:** rules are stateless with no I/O, so cost per application is small and instances scale horizontally.
- **PII:** SSNs are never logged or echoed in responses; request records mask them in `toString()`.
- **Logging:** log overall status and failed rule codes only.
- **Extensibility:** a new rule is one class, one line in the list and its tests.
- **Testing:** JUnit 5 unit tests per rule with boundaries, an engine test for order and status, and MockMvc tests using both sample payloads.
- **Later, if needed:** rules versioned by award year, batch endpoint, externalized thresholds, metrics.

## 8. Repository and tooling

- No JDK or Maven is on the `PATH`. A JDK 21 install is needed; the Maven wrapper covers Maven.
- The existing `README.md` is UTF-16 and will be rewritten as UTF-8.
- Deliverables: source, tests, `README.md` and `DECISIONS.md` (distilled from this file).
- The assignment text file stays out of git.
