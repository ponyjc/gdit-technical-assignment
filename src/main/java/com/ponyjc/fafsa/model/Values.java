package com.ponyjc.fafsa.model;

final class Values {

	private Values() {
	}

	static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value;
	}

	static String mask(String value) {
		return value == null ? null : "***";
	}

}
