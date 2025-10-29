package com.codescroll.plugins.controllertester.util;

import java.io.PrintStream;
import java.util.Map;

import com.codescroll.plugins.controllertester.buildoption.AIExecutionOption;
import com.codescroll.plugins.controllertester.buildoption.IBuildOption;
import com.codescroll.plugins.controllertester.buildoption.ProjectSettingOption;
import com.codescroll.plugins.controllertester.buildoption.ReportOption;
import com.codescroll.plugins.controllertester.buildoption.SourceCodeUpdateOption;
import com.codescroll.plugins.controllertester.buildoption.TestExecutionOption;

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
	
	public void logBuildSummary(Map<Class<? extends IBuildOption>, IBuildOption> buildOptionsMap) {
		ProjectSettingOption projectSettingOption = (ProjectSettingOption) buildOptionsMap.get(ProjectSettingOption.class);
		SourceCodeUpdateOption sourceCodeSettingOption = (SourceCodeUpdateOption) buildOptionsMap.get(SourceCodeUpdateOption.class);
		TestExecutionOption testSettingOption = (TestExecutionOption) buildOptionsMap.get(TestExecutionOption.class);
		AIExecutionOption aiSettingOption = (AIExecutionOption) buildOptionsMap.get(AIExecutionOption.class);
		ReportOption reportOption = (ReportOption) buildOptionsMap.get(ReportOption.class);
		
		boolean isGeneralProject = projectSettingOption.isGeneralProject();
		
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
				isGeneralProject ? String.join(Const.BLANK, ITEM_PROJECT_PATH, projectSettingOption.getLocalProjectPath())
						: String.join(Const.BLANK, ITEM_PROJECT_NAME, projectSettingOption.getProjectName()));
		if (!projectSettingOption.getLocalProjectMappingFilePath().isBlank()) {
			projectInfo += Const.NEXT_LINE;
			projectInfo = String.join(Const.BLANK, ITEM_PROJECT_MAPPING_FILE_PATH, projectSettingOption.getLocalProjectMappingFilePath());
		}

		String gitInfo;
		if (sourceCodeSettingOption.isSourceCodeOption()) {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeSettingOption.isSourceCodeOption()), Const.NEXT_LINE,
					ITEM_GIT_REMOTE_URL, sourceCodeSettingOption.getGitSourcePath(), Const.NEXT_LINE, ITEM_ROOT_DIRECTORY, sourceCodeSettingOption.getGitSourceRootPath(), Const.NEXT_LINE, ITEM_BRANCH,
					sourceCodeSettingOption.getGitSourceBranch());
		} else {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeSettingOption.isSourceCodeOption()));
		}
		
		String projectSelfHealing;
		if (testSettingOption.isSelfHealing()) {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(testSettingOption.isSelfHealing()), Const.NEXT_LINE,
					ITEM_AUTO_COMMIT, String.valueOf(testSettingOption.isAutoCommit()), Const.NEXT_LINE, ITEM_RETRY_COUNT, testSettingOption.getRetryCount());
		} else {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(testSettingOption.isSelfHealing()));
		}
		
		String aiSelfHealing;
		if (aiSettingOption.isCodeBasedSelfHealing()) {
			aiSelfHealing = String.join(Const.BLANK, ITEM_CODE_BASED_SELF_HEALING, String.valueOf(aiSettingOption.isCodeBasedSelfHealing()),
					Const.NEXT_LINE, ITEM_RETRY_COUNT, aiSettingOption.getCodeBasedSelfHealingRetryCount());
		} else {
			aiSelfHealing = String.join(Const.BLANK, ITEM_CODE_BASED_SELF_HEALING,
					String.valueOf(aiSettingOption.isCodeBasedSelfHealing()));
		}
		
		String aiTestCreation;
		if (aiSettingOption.isCodeBasedTestCreation()) {
			aiTestCreation = String.join(Const.BLANK, ITEM_CODE_BASED_TEST_CREATION, String.valueOf(aiSettingOption.isCodeBasedTestCreation()),
					Const.NEXT_LINE, ITEM_CODE_BASED_TEST_COVERAGE_GOAL, aiSettingOption.getCodeBasedTestCoverageGoal(), Const.NEXT_LINE, ITEM_RETRY_COUNT, aiSettingOption.getCodeBasedTestRetryCount());
		} else {
			aiTestCreation = String.join(Const.BLANK, ITEM_CODE_BASED_TEST_CREATION,
					String.valueOf(aiSettingOption.isCodeBasedTestCreation()));
		}
		
		String projectHtmlReport = String.join(Const.BLANK, ITEM_HTML_REPORT, String.valueOf(reportOption.isHtmlReport()));
		String projectPdfReport = String.join(Const.BLANK, ITEM_PDF_REPORT, String.valueOf(reportOption.isPdfReport()));
		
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
