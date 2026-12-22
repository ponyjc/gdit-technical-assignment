package com.ponyjc.fafsa.validation;

import static com.ponyjc.fafsa.model.DependencyStatus.INDEPENDENT;
import static com.ponyjc.fafsa.model.MaritalStatus.MARRIED;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import com.ponyjc.fafsa.TestApplications;
import com.ponyjc.fafsa.model.FafsaApplication;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class RuleOrderTest {

	private final Clock clock = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);

	@ParameterizedTest
	@MethodSource
	void reversedOrderGivesSameResults(FafsaApplication app) {
		List<ValidationRule> rules = ValidationConfig.fafsaRules(clock);
		List<ValidationRule> reversed = new ArrayList<>(rules);
		Collections.reverse(reversed);

		ValidationResult expected = new ValidationEngine(rules).validate(app);
		ValidationResult actual = new ValidationEngine(reversed).validate(app);

		assertThat(expected.results()).hasSize(9);
		assertThat(actual.status()).isEqualTo(expected.status());
		assertThat(actual.results()).containsExactlyInAnyOrderElementsOf(expected.results());
	}

	static Stream<Named<FafsaApplication>> reversedOrderGivesSameResults() {
		return Stream.of(
				Named.of("valid", TestApplications.valid().build()),
				Named.of("invalid", TestApplications.valid()
						.ssn("invalid")
						.dateOfBirth(LocalDate.of(2015, 1, 1))
						.maritalStatus(MARRIED)
						.numberInHousehold(2)
						.numberInCollege(5)
						.studentIncome("-1000")
						.parentIncome(null)
						.stateOfResidence("XX")
						.build()),
				Named.of("empty", new FafsaApplication(null, null, null, null, null, null, null)),
				Named.of("warning", TestApplications.valid().dependencyStatus(INDEPENDENT).build()));
	}

}
