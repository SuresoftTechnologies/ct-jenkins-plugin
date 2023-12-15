package com.codescroll.plugins.controllertester.model;

public class SelfHealingResult {
	private int tryNumber;
    private boolean success;
    private TestResult testResult;
    private ResourceMap resourceMap;

    public int getTryNumber() {
        return tryNumber;
    }

    public boolean isSuccess() {
        return success;
    }

    public TestResult getTestResult() {
        return testResult;
    }

    public ResourceMap getResourceMap() {
		return resourceMap;
	}
}
