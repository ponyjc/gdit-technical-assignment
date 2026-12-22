package com.ponyjc.fafsa.validation.rules;

import static com.ponyjc.fafsa.model.DependencyStatus.INDEPENDENT;
import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.Severity;
import org.junit.jupiter.api.Test;

class IndependentParentIncomeRuleTest {

	private final IndependentParentIncomeRule rule = new IndependentParentIncomeRule();

	@Test
	void independentWithParentIncomeFails() {
		FafsaApplication app = TestApplications.valid().dependencyStatus(INDEPENDENT).build();

		assertThat(rule.severity()).isEqualTo(Severity.WARNING);
		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("income.parentIncome");
	}

	@Test
	void independentWithoutParentIncomePasses() {
		FafsaApplication app = TestApplications.valid().dependencyStatus(INDEPENDENT).parentIncome(null).build();

		assertThat(rule.validate(app)).isEmpty();
	}

	@Test
	void skippedUnlessIndependent() {
		assertThat(rule.appliesTo(TestApplications.valid().build())).isFalse();
	}

}
