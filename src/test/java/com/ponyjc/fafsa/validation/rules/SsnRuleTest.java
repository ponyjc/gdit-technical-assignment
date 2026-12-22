package com.ponyjc.fafsa.validation.rules;

import static com.ponyjc.fafsa.model.MaritalStatus.MARRIED;
import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SsnRuleTest {

	private final SsnRule rule = new SsnRule();

	@Test
	void nineDigitsPasses() {
		assertThat(rule.validate(TestApplications.valid().build())).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "12345678", "1234567890", "123-45-6789", "12345678a", " 123456789" })
	void invalidFormatFails(String ssn) {
		FafsaApplication app = TestApplications.valid().ssn(ssn).build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("studentInfo.ssn");
	}

	@Test
	void marriedSpouseSsnIsChecked() {
		FafsaApplication app = TestApplications.valid()
				.ssn(null)
				.maritalStatus(MARRIED)
				.spouse("Sam", "Smith", "123")
				.build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("spouseInfo.ssn");
	}

	@Test
	void bothInvalidSsnsAreReported() {
		FafsaApplication app = TestApplications.valid()
				.ssn("abc")
				.maritalStatus(MARRIED)
				.spouse("Sam", "Smith", "123")
				.build();

		assertThat(rule.validate(app))
				.extracting(FieldError::field)
				.containsExactly("studentInfo.ssn", "spouseInfo.ssn");
	}

	@Test
	void singleApplicantSpouseSsnIsIgnored() {
		FafsaApplication app = TestApplications.valid().spouse("Sam", "Smith", "123").build();

		assertThat(rule.validate(app)).isEmpty();
	}

	@Test
	void skippedWithoutAnySsn() {
		FafsaApplication app = TestApplications.valid().ssn(null).spouse("Sam", "Smith", "123").build();

		assertThat(rule.appliesTo(app)).isFalse();
	}

	@Test
	void messageDoesNotContainSsn() {
		FafsaApplication app = TestApplications.valid().ssn("987-65-4321").build();

		assertThat(rule.validate(app))
				.singleElement()
				.satisfies(error -> assertThat(error.message()).doesNotContain("987-65-4321"));
	}

}
