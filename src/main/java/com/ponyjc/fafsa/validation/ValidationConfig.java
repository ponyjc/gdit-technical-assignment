package com.ponyjc.fafsa.validation;

import java.time.Clock;
import java.util.List;

import com.ponyjc.fafsa.validation.rules.DependencyStatusRule;
import com.ponyjc.fafsa.validation.rules.HouseholdRule;
import com.ponyjc.fafsa.validation.rules.IncomeRule;
import com.ponyjc.fafsa.validation.rules.IndependentParentIncomeRule;
import com.ponyjc.fafsa.validation.rules.MaritalStatusRule;
import com.ponyjc.fafsa.validation.rules.RequiredFieldsRule;
import com.ponyjc.fafsa.validation.rules.SsnRule;
import com.ponyjc.fafsa.validation.rules.StateCodeRule;
import com.ponyjc.fafsa.validation.rules.StudentAgeRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValidationConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	ValidationEngine validationEngine(Clock clock) {
		return new ValidationEngine(fafsaRules(clock));
	}

	/** The edits applied to every application. List order is the order of the results. */
	static List<ValidationRule> fafsaRules(Clock clock) {
		return List.of(
				new RequiredFieldsRule(),
				new SsnRule(),
				new StudentAgeRule(clock),
				new DependencyStatusRule(),
				new MaritalStatusRule(),
				new IncomeRule(),
				new HouseholdRule(),
				new StateCodeRule(),
				new IndependentParentIncomeRule());
	}

}
