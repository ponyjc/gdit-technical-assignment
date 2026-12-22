package com.ponyjc.fafsa.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ponyjc.fafsa.TestApplications;
import org.junit.jupiter.api.Test;

class FafsaApplicationTest {

	@Test
	void toStringMasksSsns() {
		FafsaApplication app = TestApplications.valid()
				.ssn("123456789")
				.spouse("Sam", "Smith", "987654321")
				.build();

		assertThat(app.toString()).doesNotContain("123456789", "987654321");
	}

	@Test
	void missingSsnIsNotShownAsMasked() {
		FafsaApplication app = TestApplications.valid().ssn(null).build();

		assertThat(app.toString()).contains("ssn=null").doesNotContain("***");
	}

	@Test
	void missingNestedObjectsBecomeEmpty() {
		FafsaApplication app = new FafsaApplication(null, null, null, null, null, null, null);

		assertThat(app.studentInfo()).isEqualTo(new StudentInfo(null, null, null, null));
		assertThat(app.spouseInfo()).isEqualTo(new SpouseInfo(null, null, null));
		assertThat(app.household()).isEqualTo(new Household(null, null));
		assertThat(app.income()).isEqualTo(new Income(null, null));
	}

	@Test
	void blankStringsBecomeNull() {
		FafsaApplication app = TestApplications.valid()
				.firstName("")
				.lastName("  ")
				.ssn(" 123456789")
				.spouse(" ", "", "\t")
				.stateOfResidence(" ")
				.build();

		assertThat(app.studentInfo().firstName()).isNull();
		assertThat(app.studentInfo().lastName()).isNull();
		assertThat(app.studentInfo().ssn()).isEqualTo(" 123456789");
		assertThat(app.spouseInfo()).isEqualTo(new SpouseInfo(null, null, null));
		assertThat(app.stateOfResidence()).isNull();
	}

}
