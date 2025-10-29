package com.codescroll.plugins.controllertester.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;
import hudson.model.FreeStyleProject;

public class GeneralProjectTest {
	private static final String GENERAL_PROJECT_TEST = "/GeneralProjectTest/";
	
	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	
	/**<한글>
	 * Windows 환경에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_ko_command_is_generated_in_windows() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(false).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_IMPORT, Const.CMD_O,
						Const.CMD_INCLUDE_SRC, Const.CMD_INCLUDE_TCH)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**<한글 외>
	 * Windows 환경에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_en_command_is_generated_in_windows() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(false).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_NL, Const.CMD_EN_US,
						Const.CMD_IMPORT, Const.CMD_O, Const.CMD_INCLUDE_SRC, Const.CMD_INCLUDE_TCH)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**<한글>
	 * Linux 환경에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_ko_command_is_generated_in_linux() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_DOT_CSC, Const.CMD_IMPORT, Const.CMD_O, Const.CMD_INCLUDE_SRC,
						Const.CMD_INCLUDE_TCH)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**<한글 외>
	 * Linux 환경에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_en_command_is_generated_in_linux() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_DOT_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_IMPORT,
						Const.CMD_O, Const.CMD_INCLUDE_SRC, Const.CMD_INCLUDE_TCH)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**
	 * PathMappingFile 인자가 없는 경우 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * --mapping-file 인자, quotation mark 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_with_mappingfile_is_generated() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// --mapping-file 인자가 없고, --include-src가 있고, quotation mark 잘 들어갔는지 체크
		assertThat(resultCommand)
				.contains(Const.CMD_INCLUDE_SRC)
				.doesNotContain(Const.CMD_MAPPING_FILE_PATH, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**
	 * PathMappingFile 인자가 있는 경우 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * --mapping-file 인자, quotation mark 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_without_mappingfile_is_generated() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		String localProjectPath = Paths.get(getClass().getResource(GENERAL_PROJECT_TEST).toURI()).toString();
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, localProjectPath, new TestMappingFile(workspace, TestConst.DUMMY_MAPPING_FILE_PATH));
		String resultCommand = generalProject.getImportProjectCommand().getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// --mapping-file 인자가 있고, --include-src가 없고, quotation mark 잘 들어갔는지 체크
		assertThat(resultCommand)
				.contains(Const.CMD_MAPPING_FILE_PATH, TestConst.DUMMY_MAPPING_FILE_PATH)
				.doesNotContain(Const.CMD_INCLUDE_SRC);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	private class TestMappingFile extends MappingFile {

		private String dummyMappingFilePath;
		
		public TestMappingFile(FilePath workspace) throws IOException, InterruptedException {
			this(workspace, null);
		}
		
		public TestMappingFile(FilePath workspace, String mappingFilePath) throws IOException, InterruptedException {
			super(workspace, StringUtils.EMPTY);
			this.dummyMappingFilePath = mappingFilePath;
		}
		
		@Override
		public FilePath getTempMappingFilePath() {
			if (dummyMappingFilePath == null) {
				return null;
			} else {				
				return new FilePath(new File(dummyMappingFilePath));
			}
		}
	}
}
