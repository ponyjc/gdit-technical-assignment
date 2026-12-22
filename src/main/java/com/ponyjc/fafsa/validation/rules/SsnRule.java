package com.ponyjc.fafsa.validation.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.model.MaritalStatus;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class SsnRule implements ValidationRule {

	private static final Pattern NINE_DIGITS = Pattern.compile("\\d{9}");

	@Override
	public String code() {
		return "SSN_FORMAT";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.studentInfo().ssn() != null || spouseSsn(app) != null;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		List<FieldError> errors = new ArrayList<>();
		check(errors, app.studentInfo().ssn(), "studentInfo.ssn");
		check(errors, spouseSsn(app), "spouseInfo.ssn");
		return errors;
	}

	private static String spouseSsn(FafsaApplication app) {
		return app.maritalStatus() == MaritalStatus.MARRIED ? app.spouseInfo().ssn() : null;
	}

	private static void check(List<FieldError> errors, String ssn, String field) {
		if (ssn != null && !NINE_DIGITS.matcher(ssn).matches()) {
			errors.add(new FieldError(field,
					"Enter the Social Security number as 9 digits, without dashes or spaces."));
		}
	}

}
