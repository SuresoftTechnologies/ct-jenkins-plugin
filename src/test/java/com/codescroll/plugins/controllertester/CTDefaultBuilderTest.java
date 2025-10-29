package com.codescroll.plugins.controllertester;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.util.TestUtils;

import hudson.model.FreeStyleProject;

public class CTDefaultBuilderTest {

	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	private static final String CONFIGURE = "configure";
	private static final String CONFIG = "config";
	
	private static final String GENERAL_PROJECT = "generalProject";
	private static final String C_DATA = "C:/data";
	private static final String PATH_MAPPING_FILE = "C:/PathMappingFile.csv";
	private static final String PROJECT_TEST = "project_test";
	private static final String GIT_URL = "https://github.com/";
	private static final String ROOT = "root";
	private static final String BRANCH = "branch";
	private static final String ID = "id";
	private static final String COUNT_10 = "10";
	private static final String COUNT_5 = "5";
	private static final String PERCENT_70 = "70";
	private static final String ALL_FUNCTIONS = "allFunctions";
	
	/**
	 * 빌드 스텝 상에서 jelly를 통한 form 제출이 정상적으로 이루어지는지 확인하는 테스트
	 * @throws Exception
	 */
	@Test
	public void test_if_build_step_is_configured() throws Exception {
		
		FreeStyleProject project = TestUtils.createProject(jenkins);
		
		// Setting builder
		CTDefaultBuilder newBuilder = new CTDefaultBuilder(GENERAL_PROJECT, C_DATA, PATH_MAPPING_FILE, PROJECT_TEST,
				/* sourceCodeOption */true, GIT_URL, ROOT, BRANCH, ID, /* selfHealing */false, /* autoCommit */false,
				COUNT_10, /* createTest */ false, /* codeBasedSelfHealing */ true,
				/* codeBasedSelfHealingRetryCount */ COUNT_5, true, PERCENT_70, COUNT_5,
				/* testCreationScope */ ALL_FUNCTIONS, /* html */false, /* pdf */true);
		project.getBuildersList().add(newBuilder);
		jenkins.submit(jenkins.createWebClient().getPage(project, CONFIGURE).getFormByName(CONFIG));
		
		// checking the submitted form for builder
		assertThat(newBuilder.getProjectOption()).isEqualTo(GENERAL_PROJECT);
		assertThat(newBuilder.getLocalProjectPath()).isEqualTo(C_DATA);
		assertThat(newBuilder.getLocalProjectMappingFilePath()).isEqualTo(PATH_MAPPING_FILE);
		assertThat(newBuilder.getProjectName()).isEqualTo(PROJECT_TEST);
		assertThat(newBuilder.isSourceCodeOption()).isTrue();
		assertThat(newBuilder.getGitSourcePath()).isEqualTo(GIT_URL);
		assertThat(newBuilder.getGitSourceRootPath()).isEqualTo(ROOT);
		assertThat(newBuilder.getGitSourceBranch()).isEqualTo(BRANCH);
		assertThat(newBuilder.getCredentialsId()).isEqualTo(ID);
		assertThat(newBuilder.isSelfHealing()).isFalse();
		assertThat(newBuilder.isAutoCommit()).isFalse();
		assertThat(newBuilder.getRetryCount()).isEqualTo(COUNT_10);
		assertThat(newBuilder.isCreateTest()).isFalse();
		assertThat(newBuilder.isCodeBasedSelfHealing()).isTrue();
		assertThat(newBuilder.getCodeBasedSelfHealingRetryCount()).isEqualTo(COUNT_5);
		assertThat(newBuilder.isCodeBasedTestCreation()).isTrue();
		assertThat(newBuilder.getCodeBasedTestCoverageGoal()).isEqualTo(PERCENT_70);
		assertThat(newBuilder.getCodeBasedTestRetryCount()).isEqualTo(COUNT_5);
		assertThat(newBuilder.getTestCreationScope()).isEqualTo(ALL_FUNCTIONS);
		assertThat(newBuilder.isHtmlReport()).isFalse();
		assertThat(newBuilder.isPdfReport()).isTrue();
	}
}
