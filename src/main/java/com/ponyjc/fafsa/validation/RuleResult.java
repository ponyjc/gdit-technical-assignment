package com.ponyjc.fafsa.validation;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * The outcome of one rule. Severity is set only on a failed rule, so a pass never reads as an error.
 */
public record RuleResult(
		String rule,
		RuleOutcome outcome,
		@JsonInclude(JsonInclude.Include.NON_NULL) Severity severity,
		List<FieldError> errors) {
}
