package com.codescroll.plugins.controllertester.buildoption;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.jenkinsci.remoting.RoleChecker;

import com.codescroll.plugins.controllertester.BaseWorkPath;
import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.model.GitInfo;
import com.codescroll.plugins.controllertester.util.CTLogger;
import com.codescroll.plugins.controllertester.util.CTVersionValidator;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.GitRepositoryUtil;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.remoting.VirtualChannel;

public class SourceCodeUpdateOption implements IBuildOption {
	private final boolean sourceCodeOption;
	private final String gitSourcePath;
	private final String gitSourceRootPath;
	private final String gitSourceBranch;
	private final String credentialsId;

	public SourceCodeUpdateOption(boolean sourceCodeOption, String gitSourcePath, String gitSourceRootPath,
			String gitSourceBranch, String credentialsId) {
		this.sourceCodeOption = sourceCodeOption;
		this.gitSourcePath = gitSourcePath;
		this.gitSourceRootPath = gitSourceRootPath;
		this.gitSourceBranch = gitSourceBranch;
		this.credentialsId = credentialsId;
	}

	public boolean isSourceCodeOption() {
		return sourceCodeOption;
	}

	public String getGitSourcePath() {
		return gitSourcePath;
	}

	public String getGitSourceRootPath() {
		return gitSourceRootPath;
	}

	public String getGitSourceBranch() {
		return gitSourceBranch;
	}

	public String getCredentialsId() {
		return credentialsId;
	}

	@Override
	public boolean isEnabled() {
		return isSourceCodeOption();
	}

	@Override
	public void perform(CTCommandExecutor commandExecutor, CTProject ctProject,
			java.util.Map<Class<? extends IBuildOption>, IBuildOption> options)
			throws IOException, InterruptedException {
		BaseWorkPath baseWorkpath = new BaseWorkPath(commandExecutor.getWorkspace());

		ProjectSettingOption projectSettingOption = (ProjectSettingOption) options.get(ProjectSettingOption.class);
		CTLogger logger = new CTLogger(commandExecutor.getListener().getLogger());
		boolean canUseSynchronization = CTVersionValidator.canUseSynchronization(
				new FilePath(commandExecutor.getWorkspace().getChannel(), commandExecutor.getEnv().get(Const.CTPATH)));
		// clone sources from Git
		logger.logUpdateSourceCodeStart();
		GitInfo gitInfo = new GitInfo(getGitSourcePath(), getGitSourceRootPath(), getGitSourceBranch(),
				getCredentialsId());
		GitRepositoryUtil.cloneSources(gitInfo, baseWorkpath.getTempSourcesPath(), commandExecutor.getRun(),
				commandExecutor.getEnv(), commandExecutor.getListener());

		// update project sources to new sources
		FilePath cloneGitSourcePath = new FilePath(baseWorkpath.getTempSourcesPath(), getGitSourceRootPath());
		if (canUseSynchronization) {
			FilePath targetSourcePath = projectSettingOption.getLocalProjectMappingFilePath().isBlank()
					? ctProject.getImportedSourcePath().listDirectories().get(0)
					: ctProject.getImportedSourcePath();
			targetSourcePath.deleteRecursive();
			cloneGitSourcePath.copyRecursiveTo(targetSourcePath);
		} else {
			// compare project sources with new sources to get deleted files
			List<FilePath> importedSourceFiles = projectSettingOption.getLocalProjectMappingFilePath().isBlank()
					? ctProject.getImportedSourceFiles() // 소스 코드 포함해서 가져올 경우
					: ctProject.getImportedSourcePath().act(new FileCallable<List<FilePath>>() {
						private static final long serialVersionUID = 3547465400448009742L;

						@Override
						public List<FilePath> invoke(File file, VirtualChannel channel)
								throws IOException, InterruptedException {
							// mapping file을 쓰지 않는 경우, 대상 소스 루트의 모든 파일을 리스팅
							return FileUtils.listFiles(file, null, true).stream().map(sourceFile -> new FilePath(file))
									.collect(Collectors.toList());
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
				commandExecutor.execute(ctProject.getCommandHandler().getSyncSourceCommand(addedList, deletedList));
			}
		}
	}
}
