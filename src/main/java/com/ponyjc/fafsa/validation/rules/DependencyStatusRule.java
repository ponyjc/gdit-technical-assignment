package com.ponyjc.fafsa.validation.rules;

import java.util.List;

import com.ponyjc.fafsa.model.DependencyStatus;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class DependencyStatusRule implements ValidationRule {

	@Override
	public String code() {
		return "DEPENDENCY_STATUS";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.dependencyStatus() == DependencyStatus.DEPENDENT;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		return app.income().parentIncome() != null
				? List.of()
				: List.of(new FieldError("income.parentIncome",
						"Parent income is required for dependent students. Enter 0 if there is none."));
	}

}
