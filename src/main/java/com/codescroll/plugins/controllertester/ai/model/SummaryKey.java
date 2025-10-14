package com.codescroll.plugins.controllertester.ai.model;

import com.codescroll.plugins.controllertester.Messages;

public enum SummaryKey {
	
	SUCCESS(Messages.SummaryKey_Success()), 
	FAILURE(Messages.SummaryKey_Failure()),
	COMPILE_ERROR(Messages.SummaryKey_CompileError());

	private String title;

	SummaryKey(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}
}
