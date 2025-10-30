package com.codescroll.plugins.controllertester.buildoption;

import java.io.IOException;
import java.util.Map;

import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.CTSelfHealingAction;
import com.codescroll.plugins.controllertester.command.CommandHandler;
import com.codescroll.plugins.controllertester.command.CommandHandler.IniOption;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.util.CTLogger;
import com.codescroll.plugins.controllertester.util.CTVersionValidator;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;

public class TestExecutionOption implements IBuildOption {
	private final boolean selfHealing;
	private final String retryCount;
	private final boolean autoCommit;
	private final boolean createTest;

	public TestExecutionOption(boolean selfHealing, String retryCount, boolean autoCommit, boolean createTest) {
		this.selfHealing = selfHealing;
		this.retryCount = retryCount;
		this.autoCommit = autoCommit;
		this.createTest = createTest;
	}

	public boolean isSelfHealing() {
		return selfHealing;
	}

	public String getRetryCount() {
		return retryCount;
	}

	public boolean isAutoCommit() {
		return autoCommit;
	}

	public boolean isCreateTest() {
		return createTest;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public void perform(CTCommandExecutor commandExecutor, CTProject ctProject, Map<Class<? extends IBuildOption>, IBuildOption> options) throws IOException, InterruptedException {
		CTLogger logger = new CTLogger(commandExecutor.getListener().getLogger());
		CommandHandler commandHandler = ctProject.getCommandHandler();
		SourceCodeUpdateOption sourceCodeSettingOption = (SourceCodeUpdateOption) options
				.get(SourceCodeUpdateOption.class);
		boolean canUseSynchronization = CTVersionValidator
				.canUseSynchronization(new FilePath(commandExecutor.getWorkspace().getChannel(), commandExecutor.getEnv().get(Const.CTPATH)));

		logger.logExecuteTestStart();

		// self-healing
		if (isSelfHealing()) {
			IniOption executionOption = sourceCodeSettingOption.isSourceCodeOption()
					? IniOption.getDefault().envVars(commandExecutor.getEnv()).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(commandExecutor.getEnv()).analyze().testExecution();

			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));

			// self-healing
			commandExecutor
					.execute(commandHandler.getSelfHealingCommand(getRetryCount(), isAutoCommit()));

			if (commandHandler.getSelfHealedProjectPath().exists()) {
				commandExecutor.execute(
						commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(commandExecutor.getEnv()).selfHealing()));
			}

			if (isCreateTest() && canUseSynchronization) {
				// 새로운 함수에 테스트를 만들기를 원하는 경우 셀프힐링까지 모두 완료된 상태에서 테스트를 생성하고 실행
				commandExecutor.execute(commandHandler
						.getIniExecutionCommand(IniOption.getDefault().envVars(commandExecutor.getEnv()).createTest().testExecution()));
			}
			// 셀프 힐링 결과 액션 추가
			commandExecutor.getRun().addAction(new CTSelfHealingAction(commandExecutor.getWorkspace()));
		} else {
			// 셀프 힐링을 하지 않는 경우, sync -> 분석 -> 테스트 생성 -> 실행 한 번에
			IniOption executionOption = sourceCodeSettingOption.isSourceCodeOption()
					? IniOption.getDefault().envVars(commandExecutor.getEnv()).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(commandExecutor.getEnv()).analyze().testExecution();
			executionOption = isCreateTest() ? executionOption.createTest() : executionOption;
			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));
		}
	}
}
