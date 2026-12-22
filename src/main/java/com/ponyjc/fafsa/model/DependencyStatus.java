package com.ponyjc.fafsa.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DependencyStatus {
	@JsonProperty("dependent")
	DEPENDENT,
	@JsonProperty("independent")
	INDEPENDENT
}
