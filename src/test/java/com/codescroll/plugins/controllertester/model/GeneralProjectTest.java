package com.codescroll.plugins.controllertester.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;

import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;
import hudson.model.FreeStyleProject;

public class GeneralProjectTest {
	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	
	private static final String OPTION_PROJECT_PATH = "\\ct\\temp\\project";
	
	/**<한글>
	 * getImportProjectCommand() 에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_ko_command_is_generated() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		
		// project 이름 파싱을 위해 워크스페이스 내부에 ctmacro.json 복사 
		FilePath tempProjectPath = new FilePath(workspace, OPTION_PROJECT_PATH);
		tempProjectPath.copyFrom(GeneralProjectTest.class.getResourceAsStream(String.join(Const.EMPTY, Const.SEPARATOR, Const.CTMACRO_JSON)));
		FilePath tempPath = workspace.child(Const.TEMP);
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, tempPath.getRemote());
		String resultCommand = generalProject.getImportProjectCommand().getCommand().toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_IMPORT, Const.CMD_O, Const.CMD_INCLUDE_SRC, Const.CMD_INCLUDE_TCH)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
	
	/**<한글 외>
	 * getImportProjectCommand() 에서 일반 프로젝트 가져오기 커맨드를 적절하게 생성해주는지 확인하는 테스트
	 * import에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_import_general_project_en_command_is_generated() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		
		// project 이름 파싱을 위해 워크스페이스 내부에 ctmacro.json 복사 
		FilePath tempProjectPath = new FilePath(workspace, OPTION_PROJECT_PATH);
		tempProjectPath.copyFrom(GeneralProjectTest.class.getResourceAsStream(String.join(Const.EMPTY, Const.SEPARATOR, Const.CTMACRO_JSON)));
		FilePath tempPath = workspace.child(Const.TEMP);
		
		// [테스트 대상] 일반 프로젝트 가져오기 커맨드 생성
		GeneralProject generalProject = new GeneralProject(workspace, tempPath.getRemote());
		String resultCommand = generalProject.getImportProjectCommand().getCommand().toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_NL, Const.CMD_EN_US, Const.CMD_IMPORT, Const.CMD_O, Const.CMD_INCLUDE_SRC, Const.CMD_INCLUDE_TCH)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
}
