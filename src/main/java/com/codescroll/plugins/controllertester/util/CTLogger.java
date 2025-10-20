package com.codescroll.plugins.controllertester.util;

import java.io.PrintStream;

public class CTLogger {
	
	// for toString()
	private static final String LOG_READY_FOR_TEST = "=============== READY FOR TEST ===============";
	private static final String LOG_BUILD_START = "=============== BUILD START ===============";
	private static final String ITEM_PROJECT_TYPE = "Project Type:";
	private static final String ITEM_GENERAL = "General";
	private static final String ITEM_TEAM = "Team";
	private static final String ITEM_PROJECT_PATH = "Project Path:";
	private static final String ITEM_PROJECT_MAPPING_FILE_PATH = "> Mapping File Path:";
	private static final String ITEM_PROJECT_NAME = "Project Name:";
	private static final String ITEM_UPDATE_SOURCE_CODE = "Update Source Code:";
	private static final String ITEM_GIT_REMOTE_URL = "> Git Remote URL:";
	private static final String ITEM_ROOT_DIRECTORY = "> Root Directory:";
	private static final String ITEM_BRANCH = "> Branch:";
	private static final String ITEM_SELF_HEALING = "Self-healing:";
	private static final String ITEM_AUTO_COMMIT = "> Auto-Commit:";
	private static final String ITEM_RETRY_COUNT = "> Retry Count:";
	private static final String ITEM_CODE_BASED_SELF_HEALING = "AI Self-healing:";
	private static final String ITEM_CODE_BASED_TEST_CREATION = "AI Test Creation:";
	private static final String ITEM_CODE_BASED_TEST_COVERAGE_GOAL = "> Coverage Goal:";
	private static final String ITEM_HTML_REPORT = "HTML Report:";
	private static final String ITEM_PDF_REPORT = "PDF Report:";
	
	private static final String LOG_UPDATE_SOURCE_CODE = "=============== UPDATE SOURCE CODE ===============";
	private static final String LOG_EXECUTE_TEST = "=============== EXECUTE TEST ===============";
	private static final String LOG_SYNCHRONIZE_SOURCE_CODE = "=============== SYNCHRONIZE SOURCE CODE ===============";
	private static final String LOG_PUBLISHING_RESULTS = "=============== PUBLISH RESULTS ===============";
	
	private PrintStream printStream;
	
	public CTLogger(PrintStream printStream) {
		this.printStream = printStream;
	}
	
	/**
	 * 일반 프로젝트
	 */
	public void logBuildSummary(String localProjectPath, String localProjectMappingFilePath, boolean sourceCodeOption,
			String gitSourcePath, String gitSourceRootPath, String gitSourceBranch, boolean selfHealing,
			boolean autoCommit, String retryCount, boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount,
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount,
			boolean htmlReport, boolean pdfReport) {
		logBuildSummary(true, null, localProjectPath, localProjectMappingFilePath, sourceCodeOption, gitSourcePath,
				gitSourceRootPath, gitSourceBranch, selfHealing, autoCommit, retryCount, codeBasedSelfHealing,
				codeBasedSelfHealingRetryCount, codeBasedTestCreation, codeBasedTestCoverageGoal, codeBasedTestRetryCount, htmlReport, pdfReport);
	}
	
	/**
	 * 팀 프로젝트
	 */
	public void logBuildSummary(String projectName, boolean sourceCodeOption, String gitSourcePath,
			String gitSourceRootPath, String gitSourceBranch, boolean selfHealing, boolean autoCommit,
			String retryCount, boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount, 
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount, 
			boolean htmlReport, boolean pdfReport) {
		logBuildSummary(false, projectName, null, null, sourceCodeOption, gitSourcePath, gitSourceRootPath,
				gitSourceBranch, selfHealing, autoCommit, retryCount, codeBasedSelfHealing,
				codeBasedSelfHealingRetryCount, codeBasedTestCreation, codeBasedTestCoverageGoal, codeBasedTestRetryCount, htmlReport, pdfReport);
	}
	
	public void logBuildSummary(boolean isGeneralProject, String projectName, String localProjectPath,
			String localProjectMappingFilePath, boolean sourceCodeOption, String gitSourcePath,
			String gitSourceRootPath, String gitSourceBranch, boolean selfHealing, boolean autoCommit,
			String retryCount, boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount, 
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount, 
			boolean htmlReport, boolean pdfReport) {
		/*
		 * e.g.,)
		 * 
		 * =============== READY FOR TEST ===============

			Project Type: General
			Project Path: C:\~
			> Mapping File Path: C:\~
			Update Source Code: true
			 > Git Remote URL: git@~
			 > Root Directory: root/src
			 > Branch: master
			Self-healing : true
			 > Auto-Commit: false
			 > Retry Count: 5
			AI Self-Healing: true
			 > Retry Count: 3
			AI Test Creation: true
			 > Coverage Goal: 70
			 > Retry Count: 5
			HTML Report: true
			PDF Report: false
			
			=============== BUILD START ===============
		 * 
		 * e.g.,)
		 * 
		 * =============== READY FOR TEST ===============

			Project Type: Team
			Project Name: Test
			Update Source Code: true
			 > Git Remote URL: git@~
			 > Root Directory: root/src
			 > Branch: master
			General Self-healing : true
			 > Auto-Commit: false
			 > Retry Count: 5
			AI Self-Healing: true
			 > Retry Count: 3
			AI Test Creation: true
			 > Coverage Goal: 70
			 > Retry Count: 5
			HTML Report: true
			PDF Report: false
			
			=============== BUILD START ===============

		 */
		String projectType = String.join(Const.BLANK, ITEM_PROJECT_TYPE, isGeneralProject ? ITEM_GENERAL : ITEM_TEAM);
		String projectInfo = String.join(Const.BLANK,
				isGeneralProject ? String.join(Const.BLANK, ITEM_PROJECT_PATH, localProjectPath)
						: String.join(Const.BLANK, ITEM_PROJECT_NAME, projectName));
		if (!localProjectMappingFilePath.isBlank()) {
			projectInfo += Const.NEXT_LINE;
			projectInfo = String.join(Const.BLANK, ITEM_PROJECT_MAPPING_FILE_PATH, localProjectMappingFilePath);
		}

		String gitInfo;
		if (sourceCodeOption) {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeOption), Const.NEXT_LINE,
					ITEM_GIT_REMOTE_URL, gitSourcePath, Const.NEXT_LINE, ITEM_ROOT_DIRECTORY, gitSourceRootPath, Const.NEXT_LINE, ITEM_BRANCH,
					gitSourceBranch);
		} else {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeOption));
		}
		
		String projectSelfHealing;
		if (selfHealing) {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(selfHealing), Const.NEXT_LINE,
					ITEM_AUTO_COMMIT, String.valueOf(autoCommit), Const.NEXT_LINE, ITEM_RETRY_COUNT, retryCount);
		} else {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(selfHealing));
		}
		
		String aiSelfHealing;
		if (codeBasedSelfHealing) {
			aiSelfHealing = String.join(Const.BLANK, ITEM_CODE_BASED_SELF_HEALING, String.valueOf(codeBasedSelfHealing),
					Const.NEXT_LINE, ITEM_RETRY_COUNT, codeBasedSelfHealingRetryCount);
		} else {
			aiSelfHealing = String.join(Const.BLANK, ITEM_CODE_BASED_SELF_HEALING,
					String.valueOf(codeBasedSelfHealing));
		}
		
		String aiTestCreation;
		if (codeBasedTestCreation) {
			aiTestCreation = String.join(Const.BLANK, ITEM_CODE_BASED_TEST_CREATION, String.valueOf(codeBasedTestCreation),
					Const.NEXT_LINE, ITEM_CODE_BASED_TEST_COVERAGE_GOAL, codeBasedTestCoverageGoal, Const.NEXT_LINE, ITEM_RETRY_COUNT, codeBasedTestRetryCount);
		} else {
			aiTestCreation = String.join(Const.BLANK, ITEM_CODE_BASED_TEST_CREATION,
					String.valueOf(codeBasedTestCreation));
		}
		
		String projectHtmlReport = String.join(Const.BLANK, ITEM_HTML_REPORT, String.valueOf(htmlReport));
		String projectPdfReport = String.join(Const.BLANK, ITEM_PDF_REPORT, String.valueOf(pdfReport));
		
		printStream.println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_READY_FOR_TEST, Const.BLANK, projectType,
				projectInfo, gitInfo, projectSelfHealing, aiSelfHealing, aiTestCreation, projectHtmlReport, projectPdfReport, Const.BLANK,
				LOG_BUILD_START, Const.BLANK));
	}
	
	public void logUpdateSourceCodeStart() {
		printStream.println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_UPDATE_SOURCE_CODE, Const.BLANK));
	}
	
	public void logSynchronizeSourceCodeStart() {
		printStream.println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_SYNCHRONIZE_SOURCE_CODE, Const.BLANK));
	}
	
	public void logExecuteTestStart() {
		printStream.println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_EXECUTE_TEST, Const.BLANK));
	}
	
	public void logPublishingResultsStart() {
		printStream.println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_PUBLISHING_RESULTS, Const.BLANK));
	}
}
