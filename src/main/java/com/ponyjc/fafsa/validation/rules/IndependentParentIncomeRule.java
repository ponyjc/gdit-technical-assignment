package com.ponyjc.fafsa.validation.rules;

import java.util.List;

import com.ponyjc.fafsa.model.DependencyStatus;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.Severity;
import com.ponyjc.fafsa.validation.ValidationRule;

public class IndependentParentIncomeRule implements ValidationRule {

	@Override
	public String code() {
		return "INDEPENDENT_PARENT_INCOME";
	}

	@Override
	public Severity severity() {
		return Severity.WARNING;
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.dependencyStatus() == DependencyStatus.INDEPENDENT;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		return app.income().parentIncome() == null
				? List.of()
				: List.of(new FieldError("income.parentIncome",
						"Parent income is not used for independent students. "
								+ "Check the dependency status or remove the parent income."));
	}

}
