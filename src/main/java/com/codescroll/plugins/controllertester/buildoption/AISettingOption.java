package com.codescroll.plugins.controllertester.buildoption;

public class AISettingOption {
	private final boolean codeBasedSelfHealing;
	private final String codeBasedSelfHealingRetryCount;

	public AISettingOption(boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount) {
		this.codeBasedSelfHealing = codeBasedSelfHealing;
		this.codeBasedSelfHealingRetryCount = codeBasedSelfHealingRetryCount;
	}

	public boolean isCodeBasedSelfHealing() {
		return codeBasedSelfHealing;
	}

	public String getCodeBasedSelfHealingRetryCount() {
		return codeBasedSelfHealingRetryCount;
	}
}
