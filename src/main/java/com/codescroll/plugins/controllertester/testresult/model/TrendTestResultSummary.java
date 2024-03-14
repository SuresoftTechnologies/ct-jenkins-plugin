package com.codescroll.plugins.controllertester.testresult.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.FAILED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.PASSED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.SKIPPED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.ERROR_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.TOTALS_KEY;

public class TrendTestResultSummary implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
	private int buildNumber;
    private TestResultSummary testResultSummary;

    public TrendTestResultSummary(int buildNumber, TestResultSummary testResultSummary) {
        this.buildNumber = buildNumber;
        this.testResultSummary = testResultSummary;
    }

    public Map<String, Integer> toMap() {
        Map<String, Integer> series = new HashMap<>();
        int totalCount = testResultSummary.getTotalCount();
        int failCount = testResultSummary.getFailCount();
        int skipCount = testResultSummary.getSkipCount();
        int errorCount = testResultSummary.getErrorCount();
        series.put(TOTALS_KEY, totalCount);
        series.put(PASSED_KEY, totalCount - failCount - skipCount - errorCount);
        series.put(FAILED_KEY, failCount);
        series.put(SKIPPED_KEY, skipCount);
        series.put(ERROR_KEY, errorCount);
        return series;
    }

    public int getBuildNumber() {
        return buildNumber;
    }
    
    public String getDisplayName() {
        return "#" + buildNumber;
    }

    public TestResultSummary getTestResultSummary() {
        return testResultSummary;
    }
}
