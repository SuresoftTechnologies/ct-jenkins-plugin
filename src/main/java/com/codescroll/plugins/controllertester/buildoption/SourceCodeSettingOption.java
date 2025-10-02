package com.codescroll.plugins.controllertester.buildoption;

public class SourceCodeSettingOption {
	private final boolean sourceCodeOption;
	private final String gitSourcePath;
	private final String gitSourceRootPath;
	private final String gitSourceBranch;
	private final String credentialsId;

	public SourceCodeSettingOption(boolean sourceCodeOption, String gitSourcePath, String gitSourceRootPath,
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
}
