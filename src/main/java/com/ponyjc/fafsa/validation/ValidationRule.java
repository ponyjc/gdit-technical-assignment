package com.ponyjc.fafsa.validation;

import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;

/**
 * A single FAFSA edit. Implementations must be stateless and must not depend on other rules.
 */
public interface ValidationRule {

	String code();

	default Severity severity() {
		return Severity.ERROR;
	}

	/** Whether the application holds what this rule checks. A rule that does not apply is skipped. */
	default boolean appliesTo(FafsaApplication app) {
		return true;
	}

	/**
	 * Returns one error per problem found. An empty list means the rule passed.
	 * <p>
	 * Call this only when {@link #appliesTo} returns true. A rule may then read the data it checks without testing
	 * for null. A rule that does not override {@code appliesTo} must cope with missing data here.
	 */
	List<FieldError> validate(FafsaApplication app);

}
