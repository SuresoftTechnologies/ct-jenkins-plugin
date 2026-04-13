package com.codescroll.plugins.controllertester.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.codescroll.plugins.controllertester.ai.model.AIService;

public class AIUtilTest {

	@Rule
	public TemporaryFolder tempFolder = new TemporaryFolder();

	/**
	 * 새 models 파일 형식(Mixed case 섹션명, Azure OpenAI 포함)을 정상적으로 파싱하는지 확인
	 */
	@Test
	public void parse_new_models_format_with_azure_openai() throws IOException {
		Path modelsFile = tempFolder.newFile("models").toPath();
		Files.write(modelsFile, String.join("\r\n",
				"[OpenAI]",
				"gpt-5",
				"gpt-4.1",
				"",
				"[Azure OpenAI]",
				"gpt-5-mini",
				"gpt-4.1-mini",
				"",
				"[Anthropic]",
				"claude-sonnet-4-5",
				"",
				"[Google]",
				"gemini-2.5-pro"
		).getBytes());

		Map<AIService, List<String>> result = AIUtil.parse(modelsFile);

		assertThat(result).containsKeys(AIService.OPENAI, AIService.AZURE_OPENAI, AIService.ANTHROPIC, AIService.GOOGLE);
		assertThat(result.get(AIService.OPENAI)).containsExactly("gpt-5", "gpt-4.1");
		assertThat(result.get(AIService.AZURE_OPENAI)).containsExactly("gpt-5-mini", "gpt-4.1-mini");
		assertThat(result.get(AIService.ANTHROPIC)).containsExactly("claude-sonnet-4-5");
		assertThat(result.get(AIService.GOOGLE)).containsExactly("gemini-2.5-pro");
	}

	/**
	 * 존재하지 않는 파일 경로에 대해 빈 맵을 반환하는지 확인
	 */
	@Test
	public void parse_returns_empty_map_for_nonexistent_file() throws IOException {
		Path nonexistent = tempFolder.getRoot().toPath().resolve("nonexistent");

		Map<AIService, List<String>> result = AIUtil.parse(nonexistent);

		assertThat(result).isEmpty();
	}

	/**
	 * null 경로에 대해 빈 맵을 반환하는지 확인
	 */
	@Test
	public void parse_returns_empty_map_for_null_path() throws IOException {
		Map<AIService, List<String>> result = AIUtil.parse(null);

		assertThat(result).isEmpty();
	}

	/**
	 * serviceName 기반 매칭이 대소문자를 무시하는지 확인
	 */
	@Test
	public void parse_handles_case_insensitive_section_names() throws IOException {
		Path modelsFile = tempFolder.newFile("models_case").toPath();
		Files.write(modelsFile, String.join("\r\n",
				"[openai]",
				"gpt-5",
				"",
				"[ANTHROPIC]",
				"claude-sonnet-4-5"
		).getBytes());

		Map<AIService, List<String>> result = AIUtil.parse(modelsFile);

		assertThat(result).containsKeys(AIService.OPENAI, AIService.ANTHROPIC);
	}
}
