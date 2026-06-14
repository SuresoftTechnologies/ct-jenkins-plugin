package com.codescroll.plugins.controllertester;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.controllertester.ai.config.OpenAiGlobalConfiguration;
import com.codescroll.plugins.controllertester.ai.model.AIService;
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
		FreeStyleProject project = TestUtils.createProject(jenkins);
		
		CTBuildWrapper newWrapper = new CTBuildWrapper(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP,
				TestConst.DUMMY_TEAM_PORT, TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				true, TestConst.DUMMY_AI_SERVER_OPTION, TestConst.DUMMY_OPENAI_MODEL_OPTION);
		project.getBuildWrappersList().add(newWrapper);
		
		assertThat(newWrapper.getCtPath()).isEqualTo(TestConst.DUMMY_CT_PATH);
		assertThat(newWrapper.getTeamAddress()).isEqualTo(TestConst.DUMMY_TEAM_IP);
		assertThat(newWrapper.getTeamPort()).isEqualTo(TestConst.DUMMY_TEAM_PORT);
		assertThat(newWrapper.getLicenseOption()).isEqualTo(TestConst.FLOATING);
		assertThat(newWrapper.getServerIp()).isEqualTo(TestConst.DUMMY_SERVER_IP);
		assertThat(newWrapper.getPort()).isEqualTo(TestConst.DUMMY_SERVER_PORT);
		assertThat(newWrapper.isAiEnabled()).isTrue();
		assertThat(newWrapper.getAiServiceOption()).isEqualTo(TestConst.DUMMY_AI_SERVER_OPTION);
		assertThat(newWrapper.getAiModel()).isEqualTo(TestConst.DUMMY_OPENAI_MODEL_OPTION);
	}

	@Test
	public void test_wrapper_configuration_does_not_overwrite_global_configuration() {
		CTBuildWrapper.DescriptorImpl descriptor = new CTBuildWrapper.DescriptorImpl();
		descriptor.setGlobal(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP, TestConst.DUMMY_TEAM_PORT,
				TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);

		new CTBuildWrapper("D:\\other\\ct", "9.9.9.9", "59999", TestConst.FLOATING, "8.8.8.8", "58888",
				true, TestConst.DUMMY_AI_SERVER_OPTION, TestConst.DUMMY_OPENAI_MODEL_OPTION);

		assertThat(descriptor.getGlobalCtPath()).isEqualTo(TestConst.DUMMY_CT_PATH);
		assertThat(descriptor.getGlobalTeamAddress()).isEqualTo(TestConst.DUMMY_TEAM_IP);
		assertThat(descriptor.getGlobalTeamPort()).isEqualTo(TestConst.DUMMY_TEAM_PORT);
		assertThat(descriptor.getGlobalServerIp()).isEqualTo(TestConst.DUMMY_SERVER_IP);
		assertThat(descriptor.getGlobalPort()).isEqualTo(TestConst.DUMMY_SERVER_PORT);
	}

	@Test
	public void test_ai_server_setting_uses_job_service_and_job_model_first() {
		CTBuildWrapper.DescriptorImpl descriptor = new CTBuildWrapper.DescriptorImpl();
		descriptor.setGlobal(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP, TestConst.DUMMY_TEAM_PORT,
				TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		descriptor.setGlobalAiServerConfigurations(Arrays.asList(
				new OpenAiGlobalConfiguration(Secret.fromString(TestConst.DUMMY_OPENAI_KEY_OPTION))));

		CTBuildWrapper wrapper = new CTBuildWrapper(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP,
				TestConst.DUMMY_TEAM_PORT, TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				true, TestConst.DUMMY_AI_SERVER_OPTION, TestConst.DUMMY_OPENAI_MODEL_OPTION);

		AIServerConfiguration setting = AIServerConfiguration.resolve(wrapper, descriptor);

		assertThat(setting.getService()).isEqualTo(AIService.OPENAI);
		assertThat(setting.getModel()).isEqualTo(TestConst.DUMMY_OPENAI_MODEL_OPTION);
		assertThat(setting.getApiKey()).isEqualTo(TestConst.DUMMY_OPENAI_KEY_OPTION);
		assertThat(setting.getValidationMessage()).isNull();
	}

	@Test
	public void test_unchecked_ai_option_disables_ai_even_if_service_is_selected() {
		CTBuildWrapper.DescriptorImpl descriptor = new CTBuildWrapper.DescriptorImpl();
		descriptor.setGlobal(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP, TestConst.DUMMY_TEAM_PORT,
				TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);

		CTBuildWrapper wrapper = new CTBuildWrapper(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP,
				TestConst.DUMMY_TEAM_PORT, TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				false, TestConst.DUMMY_AI_SERVER_OPTION, TestConst.DUMMY_OPENAI_MODEL_OPTION);

		AIServerConfiguration setting = AIServerConfiguration.resolve(wrapper, descriptor);

		assertThat(setting.isEnabled()).isFalse();
	}

	@Test
	public void test_ai_server_setting_requires_job_model_for_selected_service() {
		CTBuildWrapper.DescriptorImpl descriptor = new CTBuildWrapper.DescriptorImpl();
		descriptor.setGlobal(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP, TestConst.DUMMY_TEAM_PORT,
				TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		descriptor.setGlobalAiServerConfigurations(Arrays.asList(
				new OpenAiGlobalConfiguration(Secret.fromString(TestConst.DUMMY_OPENAI_KEY_OPTION))));

		CTBuildWrapper wrapper = new CTBuildWrapper(TestConst.DUMMY_CT_PATH, TestConst.DUMMY_TEAM_IP,
				TestConst.DUMMY_TEAM_PORT, TestConst.FLOATING, TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT,
				true, TestConst.DUMMY_AI_SERVER_OPTION, "");

		AIServerConfiguration setting = AIServerConfiguration.resolve(wrapper, descriptor);

		assertThat(setting.getService()).isEqualTo(AIService.OPENAI);
		assertThat(setting.getValidationMessage()).isEqualTo(Messages.AIServerConfiguration_MissingModel());
	}
}
