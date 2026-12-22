package com.ponyjc.fafsa.validation;

import static com.ponyjc.fafsa.model.DependencyStatus.INDEPENDENT;
import static com.ponyjc.fafsa.model.MaritalStatus.MARRIED;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import org.junit.jupiter.api.Test;

/**
 * The exact text applicants see. Every message of every rule appears here.
 */
class ErrorMessagesTest {

	private final ValidationEngine engine = new ValidationEngine(ValidationConfig
			.fafsaRules(Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC)));

	@Test
	void missingDataMessages() {
		FafsaApplication app = new FafsaApplication(null, null, null, null, null, null, null);

		assertThat(errorsFor(app)).containsExactly(
				error("studentInfo.firstName", "Enter the student's first name."),
				error("studentInfo.lastName", "Enter the student's last name."),
				error("studentInfo.ssn", "Enter the student's Social Security number."),
				error("studentInfo.dateOfBirth", "Enter the student's date of birth as YYYY-MM-DD."),
				error("dependencyStatus", "Select a dependency status: dependent or independent."),
				error("maritalStatus", "Select a marital status: single or married."),
				error("household.numberInHousehold", "Enter the number of people in the household."),
				error("household.numberInCollege", "Enter the number of household members in college."),
				error("income.studentIncome", "Enter the student's income, using 0 if there is none."),
				error("stateOfResidence", "Enter the state of legal residence as a two-letter code."));
	}

	@Test
	void messagesForTheInvalidSample() {
		FafsaApplication app = TestApplications.valid()
				.ssn("invalid")
				.dateOfBirth(LocalDate.of(2015, 1, 1))
				.maritalStatus(MARRIED)
				.numberInHousehold(2)
				.numberInCollege(5)
				.studentIncome("-1000")
				.parentIncome(null)
				.stateOfResidence("XX")
				.build();

		assertThat(errorsFor(app)).containsExactly(
				error("studentInfo.ssn", "Enter the Social Security number as 9 digits, without dashes or spaces."),
				error("studentInfo.dateOfBirth",
						"The student must be at least 14 years old. Check the date of birth."),
				error("income.parentIncome",
						"Parent income is required for dependent students. Enter 0 if there is none."),
				error("spouseInfo.firstName", "Enter the spouse's first name."),
				error("spouseInfo.lastName", "Enter the spouse's last name."),
				error("spouseInfo.ssn", "Enter the spouse's Social Security number."),
				error("income.studentIncome", "Student income cannot be negative. Enter 0 or more."),
				error("household.numberInCollege",
						"The number in college cannot exceed the number in the household."),
				error("stateOfResidence", "Enter a valid two-letter US state or territory code, such as CA."));
	}

	@Test
	void remainingMessages() {
		FafsaApplication app = TestApplications.valid()
				.maritalStatus(MARRIED)
				.spouse("Sam", "Smith", "123")
				.dependencyStatus(INDEPENDENT)
				.parentIncome("-1")
				.numberInHousehold(0)
				.numberInCollege(-1)
				.build();

		assertThat(errorsFor(app)).containsExactly(
				error("spouseInfo.ssn", "Enter the Social Security number as 9 digits, without dashes or spaces."),
				error("income.parentIncome", "Parent income cannot be negative. Enter 0 or more."),
				error("household.numberInHousehold", "The household must include at least 1 person."),
				error("household.numberInCollege", "The number in college cannot be negative."),
				error("income.parentIncome", "Parent income is not used for independent students. "
						+ "Check the dependency status or remove the parent income."));
	}

	private List<FieldError> errorsFor(FafsaApplication app) {
		return engine.validate(app)
				.results()
				.stream()
				.flatMap(result -> result.errors().stream())
				.toList();
	}

	private static FieldError error(String field, String message) {
		return new FieldError(field, message);
	}

}
