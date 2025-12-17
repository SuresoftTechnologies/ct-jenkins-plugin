package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.codescroll.plugins.controllertester.ai.AIResult;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.AIService;
import com.codescroll.plugins.controllertester.ai.model.AITestCreationResult;
import com.google.gson.Gson;

import hudson.FilePath;

public class AIUtil {
	
	private static final String CODE_BASED_TESTS_DIR = "CodeBasedTests";
	private static final String IMPORTED_DIR = "imported";
	private static final String CODEBASEDFILES_INFO_CTSON  = "codebasedfiles_info.ctson";

	public static AISelfHealingResult getAISelfHealingResult(FilePath workspace) {
		FilePath resultJson = new FilePath(workspace, Const.AI_SELF_HEALING_RESULT_CTSON);
		try {
			if (!resultJson.exists()) {
				return null;
			}
			try (Reader reader = new InputStreamReader(resultJson.read())) {
				return new Gson().fromJson(reader, AISelfHealingResult.class);
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}

		return null;
	}

	public static AITestCreationResult getAITestCreationResult(FilePath workspace) {
		FilePath resultJson = new FilePath(workspace, Const.AI_TEST_CREATION_RESULT_CTSON);
		try {
			if (!resultJson.exists()) {
				return null;
			}
			try (Reader reader = new InputStreamReader(resultJson.read())) {
				return new Gson().fromJson(reader, AITestCreationResult.class);
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}

		return null;
	}
	
	/**
	 * 결과 인터페이스에 포함된 파일만 내보낸 테스트에서 남기고 지워준 뒤 압축하는 유틸
	 * @param testExportedDir ai-result/code-based-tests
	 * @param aiResults
	 * @throws IOException
	 * @throws InterruptedException
	 */
	public static void refineAndCompressExportedTests(FilePath testExportedDir, AIResult aiResult)
			throws IOException, InterruptedException {
		if (aiResult == null) {
			return;
		}
		
		List<String> neededFiles = new ArrayList<>();
		neededFiles.addAll(aiResult.getAllResultFileNames());
		neededFiles.add(CODEBASEDFILES_INFO_CTSON);

		for (FilePath file : testExportedDir.list().get(0).listDirectories()) {
			if (file.getName().equals(CODE_BASED_TESTS_DIR)) {
				// 코드 기반 테스트 디렉터리인 경우 가져온 gtest 삭제
				FilePath importedCodeBasedTestDir = file.child(IMPORTED_DIR);
				if (importedCodeBasedTestDir.exists()) {
					importedCodeBasedTestDir.deleteRecursive();
				}
				for (FilePath codeBasedTestFile : file.list()) {
					if (!neededFiles.contains(codeBasedTestFile.getName())) {
						// 코드 기반 테스트 중 결과에 포함되지 않는 파일 삭제
						codeBasedTestFile.delete();
					}
				}
				continue;
			} else {
				// 코드 기반 테스트가 아닌 경우 디렉터리 전체 삭제 (유닛/통합 테스트, 스텁)
				file.deleteRecursive();
			}
		}

		FilePath zipFilePath = testExportedDir.getParent().child(testExportedDir.getName() + ".zip");
		testExportedDir.zip(zipFilePath);
	}
	
	/**
	 * 입력된 ctPath의 ai 플러그인 하위에서 models 파일 정보를 찾아 지원 가능한 모델 정보 추출
	 */
	public static Map<AIService, List<String>> parse(Path modelsFilePath) throws IOException {
		if (modelsFilePath == null || !modelsFilePath.toFile().exists()) {
			return new HashMap<>();
		}
		
		Map<AIService, List<String>> result = new EnumMap<>(AIService.class);

		AIService currentService = null;

		for (String line : Files.readAllLines(modelsFilePath)) {
			line = line.trim();

			if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) {
				continue;
			}

			// [SECTION]
			if (line.startsWith("[") && line.endsWith("]")) {
				String section = line.substring(1, line.length() - 1).trim();
				currentService = toAIService(section);
				result.putIfAbsent(currentService, new ArrayList<>());
				continue;
			}

			// 모델 이름
			if (currentService != null) {
				result.get(currentService).add(line);
			}
		}

		return result;
	}

	/**
	 * 입력된 section String의 값으로 지원되는 AIService 타입 탐색
	 */
	private static AIService toAIService(String section) {
		for (AIService service : AIService.values()) {
			if (section.toUpperCase().equals(service.name())) {
				return service;
			}
		}
		return null;
	}
	
	private AIUtil() {}
	
}
