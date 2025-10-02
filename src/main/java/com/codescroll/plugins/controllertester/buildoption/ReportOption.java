package com.codescroll.plugins.controllertester.buildoption;

public class ReportOption {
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
}
