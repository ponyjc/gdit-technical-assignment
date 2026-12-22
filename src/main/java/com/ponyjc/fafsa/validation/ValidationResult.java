package com.ponyjc.fafsa.validation;

import java.util.List;

public record ValidationResult(ValidationStatus status, List<RuleResult> results) {

	/** Codes of the rules that failed, warnings included. */
	public List<String> failedRules() {
		return results.stream()
				.filter(result -> result.outcome() == RuleOutcome.FAILED)
				.map(RuleResult::rule)
				.toList();
	}

}
