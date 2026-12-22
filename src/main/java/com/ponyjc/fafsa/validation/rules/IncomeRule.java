package com.ponyjc.fafsa.validation.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class IncomeRule implements ValidationRule {

	@Override
	public String code() {
		return "INCOME";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.income().studentIncome() != null || app.income().parentIncome() != null;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		List<FieldError> errors = new ArrayList<>();
		check(errors, app.income().studentIncome(), "income.studentIncome", "Student");
		check(errors, app.income().parentIncome(), "income.parentIncome", "Parent");
		return errors;
	}

	private static void check(List<FieldError> errors, BigDecimal amount, String field, String owner) {
		if (amount != null && amount.signum() < 0) {
			errors.add(new FieldError(field, owner + " income cannot be negative. Enter 0 or more."));
		}
	}

}
