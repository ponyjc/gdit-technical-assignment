package com.ponyjc.fafsa.validation.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RequiredFieldsRuleTest {

	private final RequiredFieldsRule rule = new RequiredFieldsRule();

	@Test
	void completeApplicationPasses() {
		assertThat(rule.validate(TestApplications.valid().build())).isEmpty();
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource
	void eachMissingFieldIsReported(String field, UnaryOperator<TestApplications> remove) {
		FafsaApplication app = remove.apply(TestApplications.valid()).build();

		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly(field);
	}

	static Stream<Arguments> eachMissingFieldIsReported() {
		return Stream.of(
				missing("studentInfo.firstName", app -> app.firstName(null)),
				missing("studentInfo.lastName", app -> app.lastName(null)),
				missing("studentInfo.ssn", app -> app.ssn(null)),
				missing("studentInfo.dateOfBirth", app -> app.dateOfBirth(null)),
				missing("dependencyStatus", app -> app.dependencyStatus(null)),
				missing("maritalStatus", app -> app.maritalStatus(null)),
				missing("household.numberInHousehold", app -> app.numberInHousehold(null)),
				missing("household.numberInCollege", app -> app.numberInCollege(null)),
				missing("income.studentIncome", app -> app.studentIncome(null)),
				missing("stateOfResidence", app -> app.stateOfResidence(null)));
	}

	@Test
	void emptyApplicationReportsAllFields() {
		FafsaApplication app = new FafsaApplication(null, null, null, null, null, null, null);

		assertThat(rule.validate(app)).hasSize(10);
	}

	@Test
	void blankStringCountsAsMissing() {
		FafsaApplication app = TestApplications.valid().firstName("  ").build();

		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("studentInfo.firstName");
	}

	private static Arguments missing(String field, UnaryOperator<TestApplications> remove) {
		return Arguments.of(field, remove);
	}

}
