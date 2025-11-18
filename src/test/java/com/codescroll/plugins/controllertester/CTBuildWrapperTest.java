package com.codescroll.plugins.controllertester;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.model.FreeStyleProject;
import hudson.util.Secret;

public class CTBuildWrapperTest {

	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	
	/**
	 * 빌드 환경설정 상에서 jelly를 통한 form 제출이 정상적으로 이루어지는지 확인하는 테스트
	 * @throws Exception
	 */
	@Test
	public void test_if_build_wrapper_is_configured() throws Exception {
		// 젠킨스 프로젝트 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		
		// [테스트 대상] 프로젝트에 wrapper 추가
		CTBuildWrapper newWrapper = new CTBuildWrapper(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP,
				TestConst.DUMMY_TEAM_PORT, TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				TestConst.DUMMY_AI_SERVER_OPTION, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				TestConst.DUMMY_OPENAI_MODEL_OPTION, Secret.fromString(TestConst.DUMMY_OPENAI_KEY_OPTION),
				TestConst.DUMMY_ANTHROPIC_MODEL_OPTION, Secret.fromString(TestConst.DUMMY_ANTHROPIC_KEY_OPTION),
				TestConst.DUMMY_GOOGLE_MODEL_OPTION, Secret.fromString(TestConst.DUMMY_GOOGLE_KEY_OPTION));
		project.getBuildWrappersList().add(newWrapper);
		
		// form 적용이 정상적으로 이루어졌는지 체크
		assertThat(newWrapper.getCtPath()).isEqualTo(TestConst.DUMMY_CT_PATH);
		assertThat(newWrapper.getTeamAddress()).isEqualTo(TestConst.DUMMY_TEAM_IP);
		assertThat(newWrapper.getTeamPort()).isEqualTo(TestConst.DUMMY_TEAM_PORT);
		assertThat(newWrapper.getLicenseOption()).isEqualTo(TestConst.FLOATING);
		assertThat(newWrapper.getServerIp()).isEqualTo(TestConst.DUMMY_SERVER_IP);
		assertThat(newWrapper.getPort()).isEqualTo(TestConst.DUMMY_SERVER_PORT);
		assertThat(newWrapper.getAiServiceOption()).isEqualTo(TestConst.DUMMY_AI_SERVER_OPTION);
		assertThat(newWrapper.getAliraIp()).isEqualTo(TestConst.DUMMY_SERVER_IP);
		assertThat(newWrapper.getAliraPort()).isEqualTo(TestConst.DUMMY_SERVER_PORT);
		assertThat(newWrapper.getOpenAiModel()).isEqualTo(TestConst.DUMMY_OPENAI_MODEL_OPTION);
		assertThat(newWrapper.getOpenAiKey().getPlainText()).isEqualTo(TestConst.DUMMY_OPENAI_KEY_OPTION);
		assertThat(newWrapper.getAnthropicModel()).isEqualTo(TestConst.DUMMY_ANTHROPIC_MODEL_OPTION);
		assertThat(newWrapper.getAnthropicKey().getPlainText()).isEqualTo(TestConst.DUMMY_ANTHROPIC_KEY_OPTION);
		assertThat(newWrapper.getGoogleModel()).isEqualTo(TestConst.DUMMY_GOOGLE_MODEL_OPTION);
		assertThat(newWrapper.getGoogleKey().getPlainText()).isEqualTo(TestConst.DUMMY_GOOGLE_KEY_OPTION);
	}
}
