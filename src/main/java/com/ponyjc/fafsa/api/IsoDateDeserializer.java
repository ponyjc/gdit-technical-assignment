package com.ponyjc.fafsa.api;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * Accepts only YYYY-MM-DD text. The default also reads numbers and arrays as dates.
 */
class IsoDateDeserializer extends StdDeserializer<LocalDate> {

	IsoDateDeserializer() {
		super(LocalDate.class);
	}

	@Override
	public LocalDate deserialize(JsonParser parser, DeserializationContext context) {
		if (!parser.hasToken(JsonToken.VALUE_STRING)) {
			throw context.wrongTokenException(parser, getValueType(context), JsonToken.VALUE_STRING,
					"expected YYYY-MM-DD text");
		}
		String text = parser.getString();
		if (text.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(text);
		}
		catch (DateTimeParseException ex) {
			throw context.weirdStringException(text, LocalDate.class, "expected YYYY-MM-DD");
		}
	}

}
