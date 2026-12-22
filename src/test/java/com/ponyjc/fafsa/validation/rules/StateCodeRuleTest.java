package com.ponyjc.fafsa.validation.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StateCodeRuleTest {

	private final StateCodeRule rule = new StateCodeRule();

	/** Listed here independently of the rule, so a code dropped or mistyped there is caught. */
	@ParameterizedTest
	@ValueSource(strings = {
			"AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA",
			"HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD",
			"MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH", "NJ",
			"NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC",
			"SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY",
			"DC", "PR", "GU", "VI", "AS", "MP", "ca" })
	void acceptsStatesDcAndTerritories(String state) {
		assertThat(rule.validate(livingIn(state))).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "XX", "FM", "MH", "PW", "C", "California" })
	void rejectsOtherValues(String state) {
		FafsaApplication app = livingIn(state);

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("stateOfResidence");
	}

	@Test
	void skippedWithoutState() {
		assertThat(rule.appliesTo(livingIn(null))).isFalse();
	}

	private static FafsaApplication livingIn(String state) {
		return TestApplications.valid().stateOfResidence(state).build();
	}

}
