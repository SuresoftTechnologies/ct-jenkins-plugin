package com.codescroll.plugins.controllertester.buildoption;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.ai.AIResult;
import com.codescroll.plugins.controllertester.ai.AIResultAction;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.AITestCreationResult;
import com.codescroll.plugins.controllertester.command.CommandHandler;
import com.codescroll.plugins.controllertester.command.CommandHandler.IniOption;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.util.AIUtil;
import com.codescroll.plugins.controllertester.util.CTVersionValidator;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;

public class AIExecutionOption implements IBuildOption {
	
	private static final String FOR_UNTESTED_FUNCTIONS = "untestedFunctions";
	
	private final FilePath ctPath;
	private final boolean codeBasedSelfHealing;
	private final String codeBasedSelfHealingRetryCount;
	private final boolean codeBasedTestCreation;
	private final String codeBasedTestCoverageGoal;
	private final String codeBasedTestRetryCount;
	private final String testCreationScope;

	public AIExecutionOption(String ctPath, boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount,
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount,
			String testCreationScope) {
		this.ctPath = new FilePath(new File(ctPath));
		this.codeBasedSelfHealing = codeBasedSelfHealing;
		this.codeBasedSelfHealingRetryCount = codeBasedSelfHealingRetryCount;
		this.codeBasedTestCreation = codeBasedTestCreation;
		this.codeBasedTestCoverageGoal = codeBasedTestCoverageGoal;
		this.codeBasedTestRetryCount = codeBasedTestRetryCount;
		this.testCreationScope = testCreationScope;
	}

	public boolean isCodeBasedSelfHealing() {
		return codeBasedSelfHealing;
	}

	public String getCodeBasedSelfHealingRetryCount() {
		return codeBasedSelfHealingRetryCount;
	}
	
	public boolean isCodeBasedTestCreation() {
		return codeBasedTestCreation;
	}
	
	public String getCodeBasedTestCoverageGoal() {
		return codeBasedTestCoverageGoal;
	}
	
	public String getCodeBasedTestRetryCount() {
		return codeBasedTestRetryCount;
	}

	public boolean isForUntestedFunctions() {
		return testCreationScope.equals(FOR_UNTESTED_FUNCTIONS);
	}

	@Override
	public boolean isEnabled() {
		if (!CTVersionValidator.canUseCodeBasedTestCreationAndSelfHealing(ctPath)) {
			return false;
		}
		return isCodeBasedSelfHealing() || isCodeBasedTestCreation();
	}

	@Override
	public void perform(CTCommandExecutor commandExecutor, CTProject ctProject,
			Map<Class<? extends IBuildOption>, IBuildOption> options) throws IOException, InterruptedException {
		CommandHandler commandHandler = ctProject.getCommandHandler();
		Set<AIResult> aiResults = new HashSet<>();

		// AI self-healing
		AISelfHealingResult aiSelfHealingResult = null;
		if (isCodeBasedSelfHealing()) {
			commandExecutor.execute(commandHandler.getAISelfHealingCommand(getCodeBasedSelfHealingRetryCount()));
			aiSelfHealingResult = AIUtil.getAISelfHealingResult(commandExecutor.getWorkspace());
			if (aiSelfHealingResult != null) {
				aiResults.add(aiSelfHealingResult);
			}
		}

		// AI-based test generation
		AITestCreationResult aiTestCreationResult = null;
		if (isCodeBasedTestCreation()) {
			commandExecutor.execute(commandHandler.getAITestCreationCommand(getCodeBasedTestCoverageGoal(),
					getCodeBasedTestRetryCount(), isForUntestedFunctions()));
			aiTestCreationResult = AIUtil.getAITestCreationResult(commandExecutor.getWorkspace());
			if (aiTestCreationResult != null) {
				aiResults.add(aiTestCreationResult);
			}
		}

		if (aiTestCreationResult != null || aiSelfHealingResult != null) {
			commandExecutor.getRun().addAction(new AIResultAction(aiTestCreationResult, aiSelfHealingResult));

			// 내보낸 테스트 파일 중 결과에 포함되지 않은 파일을 삭제
			AIUtil.refineAndCompressExportedTests(commandExecutor.getWorkspace().child(Const.AI_TEST_EXPORT_PATH),
					aiResults);

			// 최종 결과 리포트 생성
			commandExecutor.execute(
					commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(commandExecutor.getEnv())));
		}
	}
}
