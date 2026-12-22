package com.ponyjc.fafsa.model;

import java.time.LocalDate;

public record StudentInfo(String firstName, String lastName, String ssn, LocalDate dateOfBirth) {

	public StudentInfo {
		firstName = Values.blankToNull(firstName);
		lastName = Values.blankToNull(lastName);
		ssn = Values.blankToNull(ssn);
	}

	@Override
	public String toString() {
		return "StudentInfo[firstName=%s, lastName=%s, ssn=%s, dateOfBirth=%s]"
				.formatted(firstName, lastName, Values.mask(ssn), dateOfBirth);
	}

}
