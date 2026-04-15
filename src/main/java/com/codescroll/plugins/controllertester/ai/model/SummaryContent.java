package com.codescroll.plugins.controllertester.ai.model;

import java.util.List;

import com.google.gson.annotations.SerializedName;

public class SummaryContent {
	
	@SerializedName("SUMMARY")
	private List<SummaryItem> summary;
	
	@SerializedName("TOTAL_COVERAGE")
    private List<CoverageItem> totalCoverage;

    public List<SummaryItem> getSummary() {
        return summary;
    }

    public void setSummary(List<SummaryItem> summary) {
        this.summary = summary;
    }

    public List<CoverageItem> getTotalCoverage() {
        return totalCoverage;
    }

    public void setTotalCoverage(List<CoverageItem> totalCoverage) {
        this.totalCoverage = totalCoverage;
    }
}
