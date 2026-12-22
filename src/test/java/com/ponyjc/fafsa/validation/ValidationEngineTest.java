package com.ponyjc.fafsa.validation;

import static com.ponyjc.fafsa.validation.Severity.ERROR;
import static com.ponyjc.fafsa.validation.Severity.WARNING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import org.junit.jupiter.api.Test;

class ValidationEngineTest {

	private final FafsaApplication app = TestApplications.valid().build();

	@Test
	void passingRuleIsReportedAsPassed() {
		ValidationResult result = validate(passing("FIRST"));

		assertThat(result.status()).isEqualTo(ValidationStatus.VALID);
		assertThat(result.results())
				.containsExactly(new RuleResult("FIRST", RuleOutcome.PASSED, ERROR, List.of()));
	}

	@Test
	void failingRuleKeepsEveryError() {
		FieldError first = new FieldError("a", "a is wrong");
		FieldError second = new FieldError("b", "b is wrong");

		ValidationResult result = validate(rule("FIRST", ERROR, first, second));

		assertThat(result.results())
				.containsExactly(new RuleResult("FIRST", RuleOutcome.FAILED, ERROR, List.of(first, second)));
	}

	@Test
	void ruleThatDoesNotApplyIsSkippedAndNotRun() {
		ValidationRule rule = new ValidationRule() {
			@Override
			public String code() {
				return "FIRST";
			}

			@Override
			public boolean appliesTo(FafsaApplication application) {
				return false;
			}

			@Override
			public List<FieldError> validate(FafsaApplication application) {
				throw new AssertionError("a skipped rule must not run");
			}
		};

		ValidationResult result = validate(rule);

		assertThat(result.status()).isEqualTo(ValidationStatus.VALID);
		assertThat(result.results())
				.containsExactly(new RuleResult("FIRST", RuleOutcome.SKIPPED, ERROR, List.of()));
	}

	@Test
	void allRulesRunAfterAFailureInListOrder() {
		ValidationResult result = validate(failing("FIRST", ERROR), passing("SECOND"), failing("THIRD", ERROR));

		assertThat(result.results())
				.extracting(RuleResult::rule, RuleResult::outcome)
				.containsExactly(
						tuple("FIRST", RuleOutcome.FAILED),
						tuple("SECOND", RuleOutcome.PASSED),
						tuple("THIRD", RuleOutcome.FAILED));
		assertThat(result.failedRules()).containsExactly("FIRST", "THIRD");
	}

	@Test
	void statusReflectsWorstSeverity() {
		assertThat(validate(passing("FIRST"), failing("SECOND", WARNING)).status())
				.isEqualTo(ValidationStatus.VALID_WITH_WARNINGS);
		assertThat(validate(failing("FIRST", ERROR), failing("SECOND", WARNING)).status())
				.isEqualTo(ValidationStatus.INVALID);
		assertThat(validate(failing("FIRST", WARNING), failing("SECOND", ERROR)).status())
				.isEqualTo(ValidationStatus.INVALID);
	}

	private ValidationResult validate(ValidationRule... rules) {
		return new ValidationEngine(List.of(rules)).validate(app);
	}

	private static ValidationRule passing(String code) {
		return rule(code, ERROR);
	}

	private static ValidationRule failing(String code, Severity severity) {
		return rule(code, severity, new FieldError("field", "message"));
	}

	private static ValidationRule rule(String code, Severity severity, FieldError... errors) {
		return new ValidationRule() {
			@Override
			public String code() {
				return code;
			}

			@Override
			public Severity severity() {
				return severity;
			}

			@Override
			public List<FieldError> validate(FafsaApplication application) {
				return List.of(errors);
			}
		};
	}

}
