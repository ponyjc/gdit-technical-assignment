package com.ponyjc.fafsa.api;

import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;

/**
 * Reports unreadable requests by field name only. The parser's own messages quote submitted values,
 * so they are neither returned nor logged.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail(ex));
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	private static String detail(HttpMessageNotReadableException ex) {
		String field = ex.getCause() instanceof JacksonException cause ? fieldPath(cause) : "";
		return field.isEmpty()
				? "The request body could not be read. Send a JSON object with no repeated fields."
				: "Could not read field '" + field + "'. Check its name, type and format, and that nothing is repeated.";
	}

	private static String fieldPath(JacksonException ex) {
		return ex.getPath()
				.stream()
				.map(JacksonException.Reference::getPropertyName)
				.filter(Objects::nonNull)
				.collect(Collectors.joining("."));
	}

}
