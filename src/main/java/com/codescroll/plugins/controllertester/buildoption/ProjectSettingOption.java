package com.codescroll.plugins.controllertester.buildoption;

import java.io.IOException;
import java.util.Map;

import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.model.CTProject;

import hudson.Util;

public class ProjectSettingOption implements IBuildOption {
	
	private static final String GENERAL_PROJECT = "generalProject";
	
	private final String projectOption;
	private String projectName;
	private final String localProjectPath;
	private final String localProjectMappingFilePath;

	public ProjectSettingOption(String projectOption, String projectName, String localProjectPath,
			String localProjectMappingFilePath) {
		this.projectOption = projectOption;
		this.projectName = projectName;
		this.localProjectPath = Util.fixNull(localProjectPath);
		this.localProjectMappingFilePath = Util.fixNull(localProjectMappingFilePath);
	}

	public boolean isGeneralProject() {
		return projectOption.equals(GENERAL_PROJECT);
	}
	
	public void setProjectName(String projectName) {
		this.projectName = projectName;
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

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public void perform(CTCommandExecutor commandExecutor, CTProject ctProject, Map<Class<? extends IBuildOption>, IBuildOption> options) throws IOException, InterruptedException {
		// do nothing
	}
}
