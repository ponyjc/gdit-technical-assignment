package com.ponyjc.fafsa.model;

public record SpouseInfo(String firstName, String lastName, String ssn) {

	public SpouseInfo {
		firstName = Values.blankToNull(firstName);
		lastName = Values.blankToNull(lastName);
		ssn = Values.blankToNull(ssn);
	}

	@Override
	public String toString() {
		return "SpouseInfo[firstName=%s, lastName=%s, ssn=%s]".formatted(firstName, lastName, Values.mask(ssn));
	}

}
