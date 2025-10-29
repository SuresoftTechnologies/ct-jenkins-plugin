package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import com.codescroll.plugins.controllertester.ai.AIResult;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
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
	
	private AIUtil() {}
	
}
