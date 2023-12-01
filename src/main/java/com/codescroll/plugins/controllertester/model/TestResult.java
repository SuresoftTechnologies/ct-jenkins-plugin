package com.codescroll.plugins.controllertester.model;

import java.util.EnumMap;
import java.util.Map;

import com.google.gson.annotations.SerializedName;

public class TestResult {
	
	@SerializedName("Integration")
	private Map<TestResultType, Integer> integration = new EnumMap<>(TestResultType.class);
	
	@SerializedName("Unit")
	private Map<TestResultType, Integer> unit = new EnumMap<>(TestResultType.class);
	
	public Map<TestResultType, Integer> getUnit() {
		return unit;
	}

	public Map<TestResultType, Integer> getIntegration() {
		return integration;
	}
}
