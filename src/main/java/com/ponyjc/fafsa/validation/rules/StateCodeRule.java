package com.ponyjc.fafsa.validation.rules;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.FieldError;
import com.ponyjc.fafsa.validation.ValidationRule;

public class StateCodeRule implements ValidationRule {

	/** The 50 states, then DC and the five inhabited territories. */
	private static final Set<String> CODES = Set.of(
			"AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA",
			"HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD",
			"MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH", "NJ",
			"NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC",
			"SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY",
			"DC", "PR", "GU", "VI", "AS", "MP");

	@Override
	public String code() {
		return "STATE_CODE";
	}

	@Override
	public boolean appliesTo(FafsaApplication app) {
		return app.stateOfResidence() != null;
	}

	@Override
	public List<FieldError> validate(FafsaApplication app) {
		return CODES.contains(app.stateOfResidence().toUpperCase(Locale.ROOT))
				? List.of()
				: List.of(new FieldError("stateOfResidence",
						"Enter a valid two-letter US state or territory code, such as CA."));
	}

}
