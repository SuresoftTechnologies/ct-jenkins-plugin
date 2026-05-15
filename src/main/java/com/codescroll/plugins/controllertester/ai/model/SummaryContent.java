package com.codescroll.plugins.controllertester.ai.model;

import java.util.Collections;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class SummaryContent {

	@SerializedName("SUMMARY")
	private List<SummaryItem> summary;

	@SerializedName("STATEMENT_COVERAGE")
	private List<SummaryItem> statementCoverage;

	public List<SummaryItem> getSummary() {
		return summary != null ? summary : Collections.emptyList();
	}

	public void setSummary(List<SummaryItem> summary) {
		this.summary = summary;
	}

	public List<SummaryItem> getStatementCoverage() {
		return statementCoverage != null ? statementCoverage : Collections.emptyList();
	}

	public void setStatementCoverage(List<SummaryItem> statementCoverage) {
		this.statementCoverage = statementCoverage;
	}
}
