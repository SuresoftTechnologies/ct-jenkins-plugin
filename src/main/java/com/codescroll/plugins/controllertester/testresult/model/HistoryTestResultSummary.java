package com.codescroll.plugins.controllertester.testresult.model;

import hudson.model.Run;

public class HistoryTestResultSummary {

    private final Run<?, ?> run;
    private final int failCount;
    private final int skipCount;
    private final int passCount;
    private final int errorCount;
    private final String description;

    public HistoryTestResultSummary(Run<?, ?> run, int failCount, int skipCount, int passCount, int errorCount) {
        this(run, failCount, skipCount, passCount, errorCount, null);
    }

    public HistoryTestResultSummary(Run<?, ?> run, int failCount, int skipCount, int passCount, int errorCount, String description) {
        this.run = run;
        this.failCount = failCount;
        this.skipCount = skipCount;
        this.passCount = passCount;
        this.errorCount = errorCount;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public int getFailCount() {
        return failCount;
    }

    public int getSkipCount() {
        return skipCount;
    }

    public int getPassCount() {
        return passCount;
    }
    
    public int getErrorCount() {
		return errorCount;
	}

    public int getTotalCount() {
        return passCount + skipCount + failCount + errorCount;
    }

    public String getFullDisplayName() {
        return run.getFullDisplayName();
    }

    public String getUrl() {
        // TODO may want to try get the test object here
        return run.getUrl() + "ctTestReport/ct";
    }
}
