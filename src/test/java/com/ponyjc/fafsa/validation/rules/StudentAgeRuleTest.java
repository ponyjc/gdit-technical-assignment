package com.ponyjc.fafsa.validation.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;

class StudentAgeRuleTest {

	private final StudentAgeRule rule = ruleOn("2026-06-15");

	@Test
	void fourteenthBirthdayTodayPasses() {
		assertThat(rule.validate(bornOn("2012-06-15"))).isEmpty();
	}

	@Test
	void dayBeforeFourteenthBirthdayFails() {
		assertFails(rule.validate(bornOn("2012-06-16")));
	}

	@Test
	void futureBirthDateFails() {
		assertFails(rule.validate(bornOn("2027-01-01")));
	}

	@Test
	void leapDayBirthdayTurnsFourteenOnMarchFirst() {
		FafsaApplication app = bornOn("2012-02-29");

		assertFails(ruleOn("2026-02-28").validate(app));
		assertThat(ruleOn("2026-03-01").validate(app)).isEmpty();
	}

	@Test
	void skippedWithoutBirthDate() {
		assertThat(rule.appliesTo(TestApplications.valid().dateOfBirth(null).build())).isFalse();
	}

	private static StudentAgeRule ruleOn(String today) {
		return new StudentAgeRule(Clock.fixed(Instant.parse(today + "T12:00:00Z"), ZoneOffset.UTC));
	}

	private static FafsaApplication bornOn(String date) {
		return TestApplications.valid().dateOfBirth(LocalDate.parse(date)).build();
	}

	private static void assertFails(List<FieldError> errors) {
		assertThat(errors).extracting(FieldError::field).containsExactly("studentInfo.dateOfBirth");
	}

}
