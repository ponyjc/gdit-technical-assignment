package com.ponyjc.fafsa.validation;

import java.util.List;

public record ValidationResult(ValidationStatus status, List<RuleResult> results) {
}
