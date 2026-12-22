package com.ponyjc.fafsa.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ValidationApiTest {

	private static final String VALID = resource("valid-application.json");

	private static final String INVALID = resource("invalid-application.json");

	@Autowired
	private MockMvc mvc;

	@TestBean
	private Clock clock;

	static Clock clock() {
		return Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);
	}

	@Test
	void validSampleIsValid() throws Exception {
		send(VALID)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("VALID"))
				.andExpect(jsonPath("$.results[*].severity").isEmpty())
				.andExpect(jsonPath("$.results[?(@.outcome == 'SKIPPED')].rule",
						contains("MARITAL_STATUS", "INDEPENDENT_PARENT_INCOME")));
	}

	@Test
	void invalidSampleReportsAllSevenViolations() throws Exception {
		send(INVALID)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("INVALID"))
				.andExpect(jsonPath("$.results[?(@.outcome == 'FAILED')].rule",
						contains("SSN_FORMAT", "STUDENT_AGE", "DEPENDENCY_STATUS", "MARITAL_STATUS", "INCOME",
								"HOUSEHOLD", "STATE_CODE")));
	}

	@Test
	void warningOnlyIsValidWithWarnings() throws Exception {
		send(validWith("\"dependent\"", "\"independent\""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("VALID_WITH_WARNINGS"))
				.andExpect(jsonPath("$.results[*].severity", contains("WARNING")));
	}

	@Test
	void emptyObjectReportsRequiredFields() throws Exception {
		send("{}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("INVALID"))
				.andExpect(jsonPath("$.results[0].rule").value("REQUIRED_FIELDS"))
				.andExpect(jsonPath("$.results[0].errors.length()").value(10));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			"dependent"           | ""                       | dependencyStatus
			"single"              | "  "                     | maritalStatus
			"2003-05-15"          | ""                       | studentInfo.dateOfBirth
			"studentIncome": 5000 | "studentIncome": ""      | income.studentIncome
			"numberInCollege": 1  | "numberInCollege": " "   | household.numberInCollege
			"CA"                  | " "                      | stateOfResidence
			""")
	void blankValuesCountAsMissing(String original, String blank, String field) throws Exception {
		send(validWith(original, blank))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].errors[*].field", contains(field)));
	}

	@Test
	void malformedJsonIsRejected() throws Exception {
		send("{\"studentInfo\":")
				.andExpect(status().isBadRequest());
	}

	@Test
	void requestWithoutBodyIsRejected() throws Exception {
		send("")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail", containsString("Send a JSON object")));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			"2003-05-15"       | "2003-13-45"         | studentInfo.dateOfBirth
			"2003-05-15"       | 0                    | studentInfo.dateOfBirth
			"2003-05-15"       | [2003, 5, 15]        | studentInfo.dateOfBirth
			"dependent"        | "maybe"              | dependencyStatus
			"dependent"        | 0                    | dependencyStatus
			"numberInCollege": 1 | "numberInCollege": 1.5 | household.numberInCollege
			"123456789"          | 123456789              | studentInfo.ssn
			"Jane"               | true                   | studentInfo.firstName
			"CA"                 | 6                      | stateOfResidence
			"studentIncome": 5000 | "studentIncome": "5000" | income.studentIncome
			"numberInCollege": 1 | "numberInCollege": "1" | household.numberInCollege
			"studentIncome": 5000 | "studentIncome": true | income.studentIncome
			"numberInCollege": 1 | "numberInCollege": true | household.numberInCollege
			""")
	void unreadableValueIsRejected(String original, String replacement, String field) throws Exception {
		send(validWith(original, replacement))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail", containsString(field)));
	}

	@Test
	void unknownFieldIsRejected() throws Exception {
		send(validWith("\"parentIncome\"", "\"parentsIncome\""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail", containsString("income.parentsIncome")));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			"studentIncome": 5000    | "studentIncome": -1000, "studentIncome": 5000
			"stateOfResidence": "CA" | "stateOfResidence": "XX", "stateOfResidence": "CA"
			""")
	void repeatedFieldIsRejected(String original, String repeated) throws Exception {
		send(validWith(original, repeated))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail", containsString("repeated")));
	}

	@Test
	void responseNeverEchoesSsn() throws Exception {
		String body = send(validWith("123456789", "987-65-4321"))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(body).contains("SSN_FORMAT").doesNotContain("987-65-4321");
	}

	@Test
	void unreadableRequestDoesNotLeakValues(CapturedOutput output) throws Exception {
		// An SSN sent where an object is expected ends up in the parser's error message.
		String body = send("{\"studentInfo\": \"987654321\"}")
				.andExpect(status().isBadRequest())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(body).doesNotContain("987654321");
		assertThat(output).doesNotContain("987654321");
	}

	private ResultActions send(String body) throws Exception {
		return mvc.perform(post("/api/v1/applications/validate")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body));
	}

	private static String validWith(String original, String replacement) {
		assertThat(VALID).contains(original);
		return VALID.replace(original, replacement);
	}

	private static String resource(String name) {
		try {
			return new ClassPathResource(name).getContentAsString(StandardCharsets.UTF_8);
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

}
