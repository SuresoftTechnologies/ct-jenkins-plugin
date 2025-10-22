package com.codescroll.plugins.controllertester;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.jenkinsci.remoting.RoleChecker;

import com.codescroll.plugins.controllertester.ai.AIResult;
import com.codescroll.plugins.controllertester.ai.AIResultAction;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.AITestCreationResult;
import com.codescroll.plugins.controllertester.buildoption.AISettingOption;
import com.codescroll.plugins.controllertester.buildoption.TestSettingOption;
import com.codescroll.plugins.controllertester.buildoption.ProjectSettingOption;
import com.codescroll.plugins.controllertester.buildoption.ReportOption;
import com.codescroll.plugins.controllertester.buildoption.SourceCodeSettingOption;
import com.codescroll.plugins.controllertester.command.CommandHandler;
import com.codescroll.plugins.controllertester.command.CommandHandler.IniOption;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.model.GitInfo;
import com.codescroll.plugins.controllertester.model.MappingFile;
import com.codescroll.plugins.controllertester.util.CTVersionValidator;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.GitRepositoryUtil;
import com.codescroll.plugins.controllertester.util.AIUtil;
import com.codescroll.plugins.controllertester.util.CTLogger;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.remoting.VirtualChannel;

public class DefaultBuildPerformer {

	private static final String GENERAL_PROJECT = "generalProject";

	private final ProjectSettingOption projectSettingOption;
	private final SourceCodeSettingOption sourceCodeSettingOption;
	private final TestSettingOption testSettingOption;
	private final AISettingOption aiSettingOption;
	private final ReportOption reportOption;

	public DefaultBuildPerformer(ProjectSettingOption projectSettingOption,
			SourceCodeSettingOption sourceCodeSettingOption, TestSettingOption testSettingOption,
			AISettingOption aiSettingOption, ReportOption reportOption) {
		this.projectSettingOption = projectSettingOption;
		this.sourceCodeSettingOption = sourceCodeSettingOption;
		this.testSettingOption = testSettingOption;
		this.aiSettingOption = aiSettingOption;
		this.reportOption = reportOption;
	}

	public void performCommandExecution(Run<?, ?> run, FilePath workspace, EnvVars env,
			CTCommandExecutor commandExecutor, TaskListener listener, BaseWorkPath baseWorkpath)
			throws IOException, InterruptedException {
		CTLogger logger = new CTLogger(listener.getLogger());
		if (isGeneralProject(projectSettingOption.getProjectOption())) {
			logger.logBuildSummary(projectSettingOption.getLocalProjectPath(),
					projectSettingOption.getLocalProjectMappingFilePath(), sourceCodeSettingOption.isSourceCodeOption(),
					sourceCodeSettingOption.getGitSourcePath(), sourceCodeSettingOption.getGitSourceRootPath(),
					sourceCodeSettingOption.getGitSourceBranch(), testSettingOption.isSelfHealing(),
					testSettingOption.isAutoCommit(), testSettingOption.getRetryCount(),
					aiSettingOption.isCodeBasedSelfHealing(), aiSettingOption.getCodeBasedSelfHealingRetryCount(),
					aiSettingOption.isCodeBasedTestCreation(), aiSettingOption.getCodeBasedTestCoverageGoal(),
					aiSettingOption.getCodeBasedTestRetryCount(), reportOption.isHtmlReport(),
					reportOption.isPdfReport());
		} else {
			logger.logBuildSummary(projectSettingOption.getProjectName(), sourceCodeSettingOption.isSourceCodeOption(),
					sourceCodeSettingOption.getGitSourcePath(), sourceCodeSettingOption.getGitSourceRootPath(),
					sourceCodeSettingOption.getGitSourceBranch(), testSettingOption.isSelfHealing(),
					testSettingOption.isAutoCommit(), testSettingOption.getRetryCount(),
					aiSettingOption.isCodeBasedSelfHealing(), aiSettingOption.getCodeBasedSelfHealingRetryCount(),
					aiSettingOption.isCodeBasedTestCreation(), aiSettingOption.getCodeBasedTestCoverageGoal(),
					aiSettingOption.getCodeBasedTestRetryCount(), reportOption.isHtmlReport(),
					reportOption.isPdfReport());
		}

		// 사용자가 입력한 mapping file 경로가 있을 경우 임시로 복사해둔 mapping file 경로를 사용
		MappingFile resolvedMappingFile = new MappingFile(workspace,
				projectSettingOption.getLocalProjectMappingFilePath());
		CTProject ctProject = isGeneralProject(projectSettingOption.getProjectOption())
				? CTProject.create(workspace, projectSettingOption.getLocalProjectPath(),
						projectSettingOption.getLocalProjectMappingFilePath().isBlank()
								? projectSettingOption.getLocalProjectMappingFilePath()
								: resolvedMappingFile.getTempMappingFilePath().getRemote())
				: CTProject.create(workspace, projectSettingOption.getProjectName(), env.get(Const.TEAM_ADDRESS),
						env.get(Const.TEAM_PORT));

		CommandHandler commandHandler = ctProject.getCommandHandler();

		// set ini
		configureIni(env, ctProject.getProjectName(), baseWorkpath.getReportPath());

		// import project
		commandExecutor.execute(ctProject.getImportProjectCommand());

		boolean canUseSynchronization = CTVersionValidator
				.canUseSynchronization(new FilePath(workspace.getChannel(), env.get(Const.CTPATH)));

		if (sourceCodeSettingOption.isSourceCodeOption()) {
			// clone sources from Git
			logger.logUpdateSourceCodeStart();
			GitInfo gitInfo = new GitInfo(sourceCodeSettingOption.getGitSourcePath(),
					sourceCodeSettingOption.getGitSourceRootPath(), sourceCodeSettingOption.getGitSourceBranch(),
					sourceCodeSettingOption.getCredentialsId());
			GitRepositoryUtil.cloneSources(gitInfo, baseWorkpath.getTempSourcesPath(), run, env, listener);

			// update project sources to new sources
			FilePath cloneGitSourcePath = new FilePath(baseWorkpath.getTempSourcesPath(),
					sourceCodeSettingOption.getGitSourceRootPath());
			if (canUseSynchronization) {
				FilePath targetSourcePath = projectSettingOption.getLocalProjectMappingFilePath().isBlank()
						? ctProject.getImportedSourcePath().listDirectories().get(0)
						: resolvedMappingFile.getTargetSourceRoot();
				targetSourcePath.deleteRecursive();
				cloneGitSourcePath.copyRecursiveTo(targetSourcePath);
			} else {
				// compare project sources with new sources to get deleted files
				List<FilePath> importedSourceFiles = projectSettingOption.getLocalProjectMappingFilePath().isBlank()
						? ctProject.getImportedSourceFiles() // 소스 코드 포함해서 가져올 경우
						: resolvedMappingFile.getTargetSourceRoot().act(new FileCallable<List<FilePath>>() {
							private static final long serialVersionUID = 3547465400448009742L;

							@Override
							public List<FilePath> invoke(File file, VirtualChannel channel)
									throws IOException, InterruptedException {
								// mapping file을 쓰지 않는 경우, 대상 소스 루트의 모든 파일을 리스팅
								return FileUtils.listFiles(file, null, true).stream()
										.map(sourceFile -> new FilePath(file)).collect(Collectors.toList());
							}

							@Override
							public void checkRoles(RoleChecker checker) throws SecurityException {
								// do nothing
							}
						});
				List<FilePath> clonedSourceFiles = PathFinder.findSourceFilesIn(baseWorkpath.getTempSourcesPath());
				List<String> deletedList = GitRepositoryUtil.getFilesOnlyInOriginals(importedSourceFiles,
						clonedSourceFiles);

				List<FilePath> clonedSourceFilesWithRoot = PathFinder.findSourceFilesIn(cloneGitSourcePath);
				GitRepositoryUtil.copyFilesKeyToValue(
						GitRepositoryUtil.getMappingFilePathPairs(importedSourceFiles, clonedSourceFilesWithRoot));

				// compare project sources with new sources to get added files
				List<String> addedList = GitRepositoryUtil.getFilesOnlyInOriginals(clonedSourceFilesWithRoot,
						importedSourceFiles);

				if (!addedList.isEmpty() || !deletedList.isEmpty()) {
					logger.logSynchronizeSourceCodeStart();
					commandExecutor.execute(commandHandler.getSyncSourceCommand(addedList, deletedList));
				}
			}
		}

		logger.logExecuteTestStart();

		// self-healing
		if (testSettingOption.isSelfHealing()) {
			IniOption executionOption = sourceCodeSettingOption.isSourceCodeOption()
					? IniOption.getDefault().envVars(env).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(env).analyze().testExecution();

			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));

			// self-healing
			commandExecutor.execute(commandHandler.getSelfHealingCommand(testSettingOption.getRetryCount(),
					testSettingOption.isAutoCommit()));

			if (commandHandler.getSelfHealedProjectPath().exists()) {
				commandExecutor.execute(
						commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(env).selfHealing()));
			}

			if (testSettingOption.isCreateTest() && canUseSynchronization) {
				// 새로운 함수에 테스트를 만들기를 원하는 경우 셀프힐링까지 모두 완료된 상태에서 테스트를 생성하고 실행
				commandExecutor.execute(commandHandler
						.getIniExecutionCommand(IniOption.getDefault().envVars(env).createTest().testExecution()));
			}
			// 셀프 힐링 결과 액션 추가
			run.addAction(new CTSelfHealingAction(workspace));
		} else {
			// 셀프 힐링을 하지 않는 경우, sync -> 분석 -> 테스트 생성 -> 실행 한 번에
			IniOption executionOption = sourceCodeSettingOption.isSourceCodeOption()
					? IniOption.getDefault().envVars(env).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(env).analyze().testExecution();
			executionOption = testSettingOption.isCreateTest() ? executionOption.createTest() : executionOption;
			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));
		}

		Set<AIResult> aiResults = new HashSet<>();
		
		// AI self-healing
		AISelfHealingResult aiSelfHealingResult = null;
		if (aiSettingOption.isCodeBasedSelfHealing()) {
			commandExecutor.execute(commandHandler.getAISelfHealingCommand(aiSettingOption.getCodeBasedSelfHealingRetryCount()));
			aiSelfHealingResult = AIUtil.getAISelfHealingResult(workspace);
			if (aiSelfHealingResult != null) {
				aiResults.add(aiSelfHealingResult);
			}
		}
		
		// AI-based test generation
		AITestCreationResult aiTestCreationResult = null;
		if (aiSettingOption.isCodeBasedTestCreation()) {
		    commandExecutor.execute(commandHandler.getAITestCreationCommand(
		            aiSettingOption.getCodeBasedTestCoverageGoal(),
		            aiSettingOption.getCodeBasedTestRetryCount()));
		    aiTestCreationResult = AIUtil.getAITestCreationResult(workspace);
		    if (aiTestCreationResult != null) {
                aiResults.add(aiTestCreationResult);
		    }
		}
		
		if (aiTestCreationResult != null || aiSelfHealingResult != null) {
			run.addAction(new AIResultAction(aiTestCreationResult, aiSelfHealingResult));

			// 내보낸 테스트 파일 중 결과에 포함되지 않은 파일을 삭제
			AIUtil.refineAndCompressExportedTests(workspace.child(Const.AI_TEST_EXPORT_PATH), aiResults);
			
			// 최종 결과 리포트 생성
			commandExecutor.execute(commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(env)));
		}
		
	}

	private boolean isGeneralProject(String projectOption) {
		return projectOption.equals(GENERAL_PROJECT);
	}

	private void configureIni(EnvVars env, String projectName, FilePath reportPath) {
		env.put(Const.NAME, projectName);

		String replacedReportPath = reportPath.getRemote().replace(Const.REV_SEPARATOR, Const.SEPARATOR);
		env.put(Const.OUTPUT_DIR, replacedReportPath);
		env.put(Const.HTML, String.valueOf(reportOption.isHtmlReport()));
		env.put(Const.PDF, String.valueOf(reportOption.isPdfReport()));
	}

}
