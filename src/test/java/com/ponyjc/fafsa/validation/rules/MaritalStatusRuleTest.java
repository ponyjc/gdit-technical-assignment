package com.ponyjc.fafsa.validation.rules;

import static com.ponyjc.fafsa.model.MaritalStatus.MARRIED;
import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MaritalStatusRuleTest {

	private final MaritalStatusRule rule = new MaritalStatusRule();

	@Test
	void marriedWithCompleteSpousePasses() {
		FafsaApplication app = TestApplications.valid()
				.maritalStatus(MARRIED)
				.spouse("Sam", "Smith", "987654321")
				.build();

		assertThat(rule.validate(app)).isEmpty();
	}

	@Test
	void marriedWithoutSpouseReportsThreeFields() {
		FafsaApplication app = TestApplications.valid().maritalStatus(MARRIED).build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app))
				.extracting(FieldError::field)
				.containsExactly("spouseInfo.firstName", "spouseInfo.lastName", "spouseInfo.ssn");
	}

	@ParameterizedTest
	@CsvSource({
			"      , Smith, 987654321, spouseInfo.firstName",
			"Sam   ,      , 987654321, spouseInfo.lastName",
			"Sam   , Smith,          , spouseInfo.ssn" })
	void eachMissingSpouseFieldIsReported(String firstName, String lastName, String ssn, String field) {
		FafsaApplication app = TestApplications.valid()
				.maritalStatus(MARRIED)
				.spouse(firstName, lastName, ssn)
				.build();

		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly(field);
	}

	@Test
	void skippedUnlessMarried() {
		assertThat(rule.appliesTo(TestApplications.valid().build())).isFalse();
	}

}
