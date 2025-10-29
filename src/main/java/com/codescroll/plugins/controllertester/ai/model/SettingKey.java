package com.codescroll.plugins.controllertester.ai.model;

import com.codescroll.plugins.controllertester.Messages;

public enum SettingKey {
	
	TARGET_COVERAGE(Messages.SettingKey_TargetCoverage());

	private String title;
	
	SettingKey(String title) {
		this.title = title;
	}
	
	public String getTitle() {
		return title;
	}
}
