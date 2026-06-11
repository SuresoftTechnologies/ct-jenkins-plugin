package com.codescroll.plugins.controllertester.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.Locale;

import org.junit.Test;

import com.codescroll.plugins.controllertester.ai.model.AIService;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;

import hudson.FilePath;

public class AIServerRegisterCommandTest {

	/**
	 * 클라우드 서비스(OpenAI, Anthropic, Google) AI 서버 등록 커맨드 생성 확인
	 */
	@Test
	public void check_if_cloud_service_command_is_generated() throws Exception {
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);

		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));

		// [테스트 대상] OpenAI AI 서버 등록 커맨드 생성
		AIServerRegisterCommand command = new AIServerRegisterCommand(workspace, AIService.OPENAI,
				TestConst.DUMMY_OPENAI_MODEL_OPTION, TestConst.DUMMY_OPENAI_KEY_OPTION, null, null);
		String result = command.getCommand(false).toList().toString();

		// 커맨드 토큰 체크
		assertThat(result)
				.contains(Const.CMD_AI, Const.CMD_O, Const.CMD_SERVICE, Const.CMD_MODEL, Const.CMD_API_KEY)
				.contains(AIService.OPENAI.getServiceName())
				.contains(TestConst.DUMMY_OPENAI_MODEL_OPTION)
				.doesNotContain(Const.CMD_BASE_URL, Const.CMD_API_VERSION);
	}

	/**
	 * LiteLLM (Base URL 포함) AI 서버 등록 커맨드 생성 확인
	 */
	@Test
	public void check_if_litellm_command_with_base_url_is_generated() throws Exception {
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);

		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));

		// [테스트 대상] LiteLLM AI 서버 등록 커맨드 생성
		AIServerRegisterCommand command = new AIServerRegisterCommand(workspace, AIService.LITELLM,
				TestConst.DUMMY_LITELLM_MODEL_OPTION, TestConst.DUMMY_LITELLM_KEY_OPTION,
				TestConst.DUMMY_LITELLM_BASE_URL, null);
		String result = command.getCommand(false).toList().toString();

		// 커맨드 토큰 체크
		assertThat(result)
				.contains(Const.CMD_AI, Const.CMD_O, Const.CMD_SERVICE, Const.CMD_MODEL, Const.CMD_API_KEY, Const.CMD_BASE_URL)
				.contains(AIService.LITELLM.getServiceName())
				.contains(TestConst.DUMMY_LITELLM_MODEL_OPTION)
				.contains(TestConst.DUMMY_LITELLM_BASE_URL)
				.doesNotContain(Const.CMD_API_VERSION);
	}

	/**
	 * Azure OpenAI (Base URL + API Version 포함) AI 서버 등록 커맨드 생성 확인
	 */
	@Test
	public void check_if_azure_openai_command_with_base_url_and_api_version_is_generated() throws Exception {
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);

		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));

		// [테스트 대상] Azure OpenAI AI 서버 등록 커맨드 생성
		AIServerRegisterCommand command = new AIServerRegisterCommand(workspace, AIService.AZURE_OPENAI,
				TestConst.DUMMY_AZURE_OPENAI_MODEL_OPTION, TestConst.DUMMY_AZURE_OPENAI_KEY_OPTION,
				TestConst.DUMMY_AZURE_OPENAI_BASE_URL, TestConst.DUMMY_AZURE_OPENAI_API_VERSION);
		String result = command.getCommand(false).toList().toString();

		// 커맨드 토큰 체크
		assertThat(result)
				.contains(Const.CMD_AI, Const.CMD_O, Const.CMD_SERVICE, Const.CMD_MODEL, Const.CMD_API_KEY,
						Const.CMD_BASE_URL, Const.CMD_API_VERSION)
				.contains(AIService.AZURE_OPENAI.getServiceName())
				.contains(TestConst.DUMMY_AZURE_OPENAI_MODEL_OPTION)
				.contains(TestConst.DUMMY_AZURE_OPENAI_BASE_URL)
				.contains(TestConst.DUMMY_AZURE_OPENAI_API_VERSION);
	}

	/**
	 * Linux 환경에서 AI 서버 등록 커맨드 생성 확인
	 */
	@Test
	public void check_if_ai_register_command_is_generated_in_linux() throws Exception {
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);

		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));

		// [테스트 대상] Anthropic AI 서버 등록 커맨드 생성 (Linux)
		AIServerRegisterCommand command = new AIServerRegisterCommand(workspace, AIService.ANTHROPIC,
				TestConst.DUMMY_ANTHROPIC_MODEL_OPTION, TestConst.DUMMY_ANTHROPIC_KEY_OPTION, null, null);
		String result = command.getCommand(true).toList().toString();

		// 커맨드 토큰 체크
		assertThat(result)
				.contains(Const.CMD_DOT_CSC, Const.CMD_AI, Const.CMD_O, Const.CMD_SERVICE, Const.CMD_MODEL, Const.CMD_API_KEY)
				.contains(AIService.ANTHROPIC.getServiceName())
				.doesNotContain(Const.CMD_CMD_EXE);
	}
}
