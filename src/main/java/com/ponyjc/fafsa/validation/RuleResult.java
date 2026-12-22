package com.ponyjc.fafsa.validation;

import java.util.List;

public record RuleResult(String rule, RuleOutcome outcome, Severity severity, List<FieldError> errors) {
}
