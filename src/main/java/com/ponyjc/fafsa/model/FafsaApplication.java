package com.ponyjc.fafsa.model;

/**
 * A submitted application. Missing sections are replaced with empty ones, so rules can read any field safely.
 */
public record FafsaApplication(
		StudentInfo studentInfo,
		DependencyStatus dependencyStatus,
		MaritalStatus maritalStatus,
		SpouseInfo spouseInfo,
		Household household,
		Income income,
		String stateOfResidence) {

	public FafsaApplication {
		studentInfo = studentInfo != null ? studentInfo : new StudentInfo(null, null, null, null);
		spouseInfo = spouseInfo != null ? spouseInfo : new SpouseInfo(null, null, null);
		household = household != null ? household : new Household(null, null);
		income = income != null ? income : new Income(null, null);
		stateOfResidence = Values.blankToNull(stateOfResidence);
	}

}
