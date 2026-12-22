package com.ponyjc.fafsa.validation;

import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;

/**
 * Runs every rule, in list order, and collects the outcome of each.
 */
public class ValidationEngine {

	private final List<ValidationRule> rules;

	public ValidationEngine(List<ValidationRule> rules) {
		this.rules = List.copyOf(rules);
	}

	public ValidationResult validate(FafsaApplication app) {
		List<RuleResult> results = rules.stream()
				.map(rule -> run(rule, app))
				.toList();
		return new ValidationResult(status(results), results);
	}

	private static RuleResult run(ValidationRule rule, FafsaApplication app) {
		if (!rule.appliesTo(app)) {
			return new RuleResult(rule.code(), RuleOutcome.SKIPPED, null, List.of());
		}
		List<FieldError> errors = List.copyOf(rule.validate(app));
		return errors.isEmpty()
				? new RuleResult(rule.code(), RuleOutcome.PASSED, null, errors)
				: new RuleResult(rule.code(), RuleOutcome.FAILED, rule.severity(), errors);
	}

	private static ValidationStatus status(List<RuleResult> results) {
		List<Severity> failed = results.stream()
				.filter(result -> result.outcome() == RuleOutcome.FAILED)
				.map(RuleResult::severity)
				.toList();
		if (failed.contains(Severity.ERROR)) {
			return ValidationStatus.INVALID;
		}
		return failed.isEmpty() ? ValidationStatus.VALID : ValidationStatus.VALID_WITH_WARNINGS;
	}

}
