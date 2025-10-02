package com.codescroll.plugins.controllertester.buildoption;

public class ProjectSettingOption {
	private final String projectOption;
	private final String projectName;
	private final String localProjectPath;
	private final String localProjectMappingFilePath;

	public ProjectSettingOption(String projectOption, String projectName, String localProjectPath,
			String localProjectMappingFilePath) {
		this.projectOption = projectOption;
		this.projectName = projectName;
		this.localProjectPath = localProjectPath;
		this.localProjectMappingFilePath = localProjectMappingFilePath;
	}

	public String getProjectOption() {
		return projectOption;
	}

	public String getProjectName() {
		return projectName;
	}

	public String getLocalProjectPath() {
		return localProjectPath;
	}

	public String getLocalProjectMappingFilePath() {
		return localProjectMappingFilePath;
	}
}
