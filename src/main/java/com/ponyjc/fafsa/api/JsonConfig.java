package com.ponyjc.fafsa.api;

import java.time.LocalDate;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.type.LogicalType;

/**
 * Stops the JSON parser from guessing. A silently converted or ignored value would hide bad data.
 */
@Configuration
public class JsonConfig {

	@Bean
	JsonMapperBuilderCustomizer strictInput() {
		return builder -> builder
				.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
				.disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
				.enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
				// Text is not read as a number or boolean, nor the reverse.
				.disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
				.withCoercionConfig(LogicalType.Textual, text -> text
						.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
						.setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
						.setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
				.addModule(new SimpleModule().addDeserializer(LocalDate.class, new IsoDateDeserializer()))
				// A blank value means missing, whatever its type.
				.withCoercionConfigDefaults(any -> any
						.setAcceptBlankAsEmpty(true)
						.setCoercion(CoercionInputShape.EmptyString, CoercionAction.AsNull));
	}

}
