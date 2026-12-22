package com.ponyjc.fafsa.validation.rules;

import static com.ponyjc.fafsa.model.DependencyStatus.INDEPENDENT;
import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;

class DependencyStatusRuleTest {

	private final DependencyStatusRule rule = new DependencyStatusRule();

	@Test
	void dependentWithParentIncomePasses() {
		assertThat(rule.validate(TestApplications.valid().build())).isEmpty();
		assertThat(rule.validate(TestApplications.valid().parentIncome("0").build())).isEmpty();
	}

	@Test
	void dependentWithoutParentIncomeFails() {
		FafsaApplication app = TestApplications.valid().parentIncome(null).build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("income.parentIncome");
	}

	@Test
	void skippedUnlessDependent() {
		FafsaApplication app = TestApplications.valid().dependencyStatus(INDEPENDENT).parentIncome(null).build();

		assertThat(rule.appliesTo(app)).isFalse();
	}

}
