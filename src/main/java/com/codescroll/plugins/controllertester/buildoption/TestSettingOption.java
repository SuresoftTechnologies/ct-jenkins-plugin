package com.codescroll.plugins.controllertester.buildoption;

public class TestSettingOption {
	private final boolean selfHealing;
	private final String retryCount;
	private final boolean autoCommit;
	private final boolean createTest;

	public TestSettingOption(boolean selfHealing, String retryCount, boolean autoCommit, boolean createTest) {
		this.selfHealing = selfHealing;
		this.retryCount = retryCount;
		this.autoCommit = autoCommit;
		this.createTest = createTest;
	}

	public boolean isSelfHealing() {
		return selfHealing;
	}

	public String getRetryCount() {
		return retryCount;
	}

	public boolean isAutoCommit() {
		return autoCommit;
	}

	public boolean isCreateTest() {
		return createTest;
	}
}
