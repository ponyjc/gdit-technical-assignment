package com.ponyjc.fafsa.validation.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HouseholdRuleTest {

	private final HouseholdRule rule = new HouseholdRule();

	@ParameterizedTest
	@ValueSource(ints = { 0, 3, 4 })
	void collegeUpToHouseholdSizePasses(int numberInCollege) {
		assertThat(rule.validate(household(4, numberInCollege))).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 1 })
	void householdOfOnePasses(int numberInCollege) {
		assertThat(rule.validate(household(1, numberInCollege))).isEmpty();
	}

	@Test
	void moreInCollegeThanHouseholdFails() {
		assertThat(rule.validate(household(2, 5)))
				.extracting(FieldError::field)
				.containsExactly("household.numberInCollege");
	}

	@Test
	void householdBelowOneFails() {
		assertThat(rule.validate(household(0, 0)))
				.extracting(FieldError::field)
				.containsExactly("household.numberInHousehold");
	}

	@Test
	void negativeCollegeCountFails() {
		assertThat(rule.validate(household(4, -1)))
				.extracting(FieldError::field)
				.containsExactly("household.numberInCollege");
	}

	@Test
	void presentCountIsCheckedWhenOtherIsMissing() {
		FafsaApplication app = household(null, -1);

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app))
				.extracting(FieldError::field)
				.containsExactly("household.numberInCollege");
	}

	@Test
	void missingCollegeCountIsNotCompared() {
		FafsaApplication app = household(4, null);

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).isEmpty();
	}

	@Test
	void skippedWithoutEitherCount() {
		assertThat(rule.appliesTo(household(null, null))).isFalse();
	}

	private static FafsaApplication household(Integer numberInHousehold, Integer numberInCollege) {
		return TestApplications.valid()
				.numberInHousehold(numberInHousehold)
				.numberInCollege(numberInCollege)
				.build();
	}

}
