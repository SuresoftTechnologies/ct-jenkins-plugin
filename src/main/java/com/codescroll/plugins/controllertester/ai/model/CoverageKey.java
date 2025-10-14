package com.codescroll.plugins.controllertester.ai.model;

import com.codescroll.plugins.controllertester.Messages;

public enum CoverageKey {
	
	TARGET_COVERAGE(Messages.CoverageKey_TargetCoverage()), 
	INIT_COVERAGE(Messages.CoverageKey_InitialCoverage()),
	FINAL_COVERAGE(Messages.CoverageKey_FinalCoverage());

	private String title;

	CoverageKey(String title) {
		this.title = title;
	}
	
	public String getTitle() {
		return title;
	}
	
}
