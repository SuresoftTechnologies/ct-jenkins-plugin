package com.codescroll.plugins.controllertester.buildoption;

public class AISettingOption {
	private final boolean codeBasedSelfHealing;
	private final String codeBasedSelfHealingRetryCount;
	private final boolean codeBasedTestCreation;
	private final String codeBasedTestCoverageGoal;
	private final String codeBasedTestRetryCount;

	public AISettingOption(boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount,
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount) {
		this.codeBasedSelfHealing = codeBasedSelfHealing;
		this.codeBasedSelfHealingRetryCount = codeBasedSelfHealingRetryCount;
		this.codeBasedTestCreation = codeBasedTestCreation;
		this.codeBasedTestCoverageGoal = codeBasedTestCoverageGoal;
		this.codeBasedTestRetryCount = codeBasedTestRetryCount;
	}

	public boolean isCodeBasedSelfHealing() {
		return codeBasedSelfHealing;
	}

	public String getCodeBasedSelfHealingRetryCount() {
		return codeBasedSelfHealingRetryCount;
	}
	
	public boolean isCodeBasedTestCreation() {
		return codeBasedTestCreation;
	}
	
	public String getCodeBasedTestCoverageGoal() {
		return codeBasedTestCoverageGoal;
	}
	
	public String getCodeBasedTestRetryCount() {
		return codeBasedTestRetryCount;
	}
	
}
