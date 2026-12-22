package com.ponyjc.fafsa.validation.rules;

import java.util.ArrayList;
import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class HouseholdRule implements ValidationRule {

	@Override
	public String code() {
		return "HOUSEHOLD";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.household().numberInHousehold() != null || app.household().numberInCollege() != null;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		Integer household = app.household().numberInHousehold();
		Integer college = app.household().numberInCollege();
		List<FieldError> errors = new ArrayList<>();
		if (household != null && household < 1) {
			errors.add(new FieldError("household.numberInHousehold",
					"The household must include at least 1 person."));
		}
		if (college != null && college < 0) {
			errors.add(new FieldError("household.numberInCollege", "The number in college cannot be negative."));
		}
		else if (household != null && college != null && college > household) {
			errors.add(new FieldError("household.numberInCollege",
					"The number in college cannot exceed the number in the household."));
		}
		return errors;
	}

}
