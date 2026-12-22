package com.ponyjc.fafsa.api;

import com.ponyjc.fafsa.model.FafsaApplication;
import com.ponyjc.fafsa.validation.ValidationEngine;
import com.ponyjc.fafsa.validation.ValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/applications")
public class ValidationController {

	private static final Logger log = LoggerFactory.getLogger(ValidationController.class);

	private final ValidationEngine engine;

	public ValidationController(ValidationEngine engine) {
		this.engine = engine;
	}

	@PostMapping("/validate")
	public ValidationResult validate(@RequestBody FafsaApplication application) {
		ValidationResult result = engine.validate(application);
		// Status and rule codes only: the application holds personal data.
		log.info("Application validated: status={}, failedRules={}", result.status(), result.failedRules());
		return result;
	}

}
