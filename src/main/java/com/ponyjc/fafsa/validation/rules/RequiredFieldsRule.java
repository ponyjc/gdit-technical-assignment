package com.ponyjc.fafsa.validation.rules;

import java.util.ArrayList;
import java.util.List;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class RequiredFieldsRule implements ValidationRule {

	@Override
	public String code() {
		return "REQUIRED_FIELDS";
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		List<FieldError> errors = new ArrayList<>();
		require(errors, app.studentInfo().firstName(), "studentInfo.firstName", "Enter the student's first name.");
		require(errors, app.studentInfo().lastName(), "studentInfo.lastName", "Enter the student's last name.");
		require(errors, app.studentInfo().ssn(), "studentInfo.ssn", "Enter the student's Social Security number.");
		require(errors, app.studentInfo().dateOfBirth(), "studentInfo.dateOfBirth",
				"Enter the student's date of birth as YYYY-MM-DD.");
		require(errors, app.dependencyStatus(), "dependencyStatus",
				"Select a dependency status: dependent or independent.");
		require(errors, app.maritalStatus(), "maritalStatus", "Select a marital status: single or married.");
		require(errors, app.household().numberInHousehold(), "household.numberInHousehold",
				"Enter the number of people in the household.");
		require(errors, app.household().numberInCollege(), "household.numberInCollege",
				"Enter the number of household members in college.");
		require(errors, app.income().studentIncome(), "income.studentIncome",
				"Enter the student's income, using 0 if there is none.");
		require(errors, app.stateOfResidence(), "stateOfResidence",
				"Enter the state of legal residence as a two-letter code.");
		return errors;
	}

	private static void require(List<FieldError> errors, Object value, String field, String message) {
		if (value == null) {
			errors.add(new FieldError(field, message));
		}
	}

}
