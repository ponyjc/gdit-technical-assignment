package com.ponyjc.fafsa.validation.rules;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class StudentAgeRule implements ValidationRule {

	private static final int MINIMUM_AGE = 14;

	private final Clock clock;

	public StudentAgeRule(Clock clock) {
		this.clock = clock;
	}

	@Override
	public String code() {
		return "STUDENT_AGE";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.studentInfo().dateOfBirth() != null;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		int age = Period.between(app.studentInfo().dateOfBirth(), LocalDate.now(clock)).getYears();
		return age >= MINIMUM_AGE
				? List.of()
				: List.of(new FieldError("studentInfo.dateOfBirth",
						"The student must be at least " + MINIMUM_AGE + " years old. Check the date of birth."));
	}

}
