package com.ponyjc.fafsa.validation.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import org.junit.jupiter.api.Test;

class IncomeRuleTest {

	private final IncomeRule rule = new IncomeRule();

	@Test
	void zeroAndPositiveIncomesPass() {
		assertThat(rule.validate(TestApplications.valid().build())).isEmpty();
		assertThat(rule.validate(TestApplications.valid().studentIncome("0").parentIncome("0").build())).isEmpty();
	}

	@Test
	void negativeStudentIncomeFails() {
		FafsaApplication app = TestApplications.valid().studentIncome("-0.01").parentIncome(null).build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("income.studentIncome");
	}

	@Test
	void negativeParentIncomeFails() {
		FafsaApplication app = TestApplications.valid().studentIncome(null).parentIncome("-1").build();

		assertThat(rule.appliesTo(app)).isTrue();
		assertThat(rule.validate(app)).extracting(FieldError::field).containsExactly("income.parentIncome");
	}

	@Test
	void bothNegativeReportsBoth() {
		FafsaApplication app = TestApplications.valid().studentIncome("-1").parentIncome("-1").build();

		assertThat(rule.validate(app))
				.extracting(FieldError::field)
				.containsExactly("income.studentIncome", "income.parentIncome");
	}

	@Test
	void skippedWithoutAnyIncome() {
		FafsaApplication app = TestApplications.valid().studentIncome(null).parentIncome(null).build();

		assertThat(rule.appliesTo(app)).isFalse();
	}

}
