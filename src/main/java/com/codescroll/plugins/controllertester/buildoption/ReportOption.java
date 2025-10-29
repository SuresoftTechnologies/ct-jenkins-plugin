package com.codescroll.plugins.controllertester.buildoption;

import java.io.IOException;
import java.util.Map;

import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.model.CTProject;

public class ReportOption implements IBuildOption {
	private final boolean htmlReport;
	private final boolean pdfReport;

	public ReportOption(boolean htmlReport, boolean pdfReport) {
		this.htmlReport = htmlReport;
		this.pdfReport = pdfReport;
	}

	public boolean isHtmlReport() {
		return htmlReport;
	}

	public boolean isPdfReport() {
		return pdfReport;
	}

	@Override
	public boolean isEnabled() {
		return isHtmlReport() || isPdfReport();
	}

	@Override
	public void perform(CTCommandExecutor commandExecutor, CTProject ctProject, Map<Class<? extends IBuildOption>, IBuildOption> options) throws IOException, InterruptedException {
		// do nothing
	}
}
