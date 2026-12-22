package com.ponyjc.fafsa;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ponyjc.fafsa.model.DependencyStatus;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.model.Household;
import com.ponyjc.fafsa.model.Income;
import com.ponyjc.fafsa.model.MaritalStatus;
import com.ponyjc.fafsa.model.SpouseInfo;
import com.ponyjc.fafsa.model.StudentInfo;

/**
 * Builds applications for tests, starting from the valid sample in the assignment.
 */
public final class TestApplications {

	private String firstName = "Jane";
	private String lastName = "Smith";
	private String ssn = "123456789";
	private LocalDate dateOfBirth = LocalDate.of(2003, 5, 15);
	private DependencyStatus dependencyStatus = DependencyStatus.DEPENDENT;
	private MaritalStatus maritalStatus = MaritalStatus.SINGLE;
	private SpouseInfo spouseInfo;
	private Integer numberInHousehold = 4;
	private Integer numberInCollege = 1;
	private BigDecimal studentIncome = new BigDecimal("5000");
	private BigDecimal parentIncome = new BigDecimal("65000");
	private String stateOfResidence = "CA";

	private TestApplications() {
	}

	public static TestApplications valid() {
		return new TestApplications();
	}

	public TestApplications firstName(String value) {
		firstName = value;
		return this;
	}

	public TestApplications lastName(String value) {
		lastName = value;
		return this;
	}

	public TestApplications ssn(String value) {
		ssn = value;
		return this;
	}

	public TestApplications dateOfBirth(LocalDate value) {
		dateOfBirth = value;
		return this;
	}

	public TestApplications dependencyStatus(DependencyStatus value) {
		dependencyStatus = value;
		return this;
	}

	public TestApplications maritalStatus(MaritalStatus value) {
		maritalStatus = value;
		return this;
	}

	public TestApplications spouse(String spouseFirstName, String spouseLastName, String spouseSsn) {
		spouseInfo = new SpouseInfo(spouseFirstName, spouseLastName, spouseSsn);
		return this;
	}

	public TestApplications numberInHousehold(Integer value) {
		numberInHousehold = value;
		return this;
	}

	public TestApplications numberInCollege(Integer value) {
		numberInCollege = value;
		return this;
	}

	public TestApplications studentIncome(String value) {
		studentIncome = amount(value);
		return this;
	}

	public TestApplications parentIncome(String value) {
		parentIncome = amount(value);
		return this;
	}

	public TestApplications stateOfResidence(String value) {
		stateOfResidence = value;
		return this;
	}

	public FafsaApplication build() {
		return new FafsaApplication(
				new StudentInfo(firstName, lastName, ssn, dateOfBirth),
				dependencyStatus,
				maritalStatus,
				spouseInfo,
				new Household(numberInHousehold, numberInCollege),
				new Income(studentIncome, parentIncome),
				stateOfResidence);
	}

	private static BigDecimal amount(String value) {
		return value == null ? null : new BigDecimal(value);
	}

}
