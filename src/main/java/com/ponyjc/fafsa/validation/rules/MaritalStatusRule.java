package com.ponyjc.fafsa.validation.rules;

import java.util.ArrayList;
import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.model.MaritalStatus;
import com.ponyjc.fafsa.model.SpouseInfo;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class MaritalStatusRule implements ValidationRule {

	@Override
	public String code() {
		return "MARITAL_STATUS";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.maritalStatus() == MaritalStatus.MARRIED;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		SpouseInfo spouse = app.spouseInfo();
		List<FieldError> errors = new ArrayList<>();
		if (spouse.firstName() == null) {
			errors.add(new FieldError("spouseInfo.firstName", "Enter the spouse's first name."));
		}
		if (spouse.lastName() == null) {
			errors.add(new FieldError("spouseInfo.lastName", "Enter the spouse's last name."));
		}
		if (spouse.ssn() == null) {
			errors.add(new FieldError("spouseInfo.ssn", "Enter the spouse's Social Security number."));
		}
		return errors;
	}

}
