package com.codescroll.plugins.controllertester;

import java.io.IOException;

import com.codescroll.plugins.controllertester.model.GeneralProject;
import com.codescroll.plugins.controllertester.model.TeamProject;

public abstract class CTProject {

	protected String projectName;
	
	public abstract Command getImportProjectCommand();
	
	public String getProjectName() {
		return projectName;
	}
	
	public static CTProject create(String localProjectPath) throws IOException, InterruptedException {
		return new GeneralProject(localProjectPath);
	}
	
	public static CTProject create(String projectName, String address, String port) {
		return new TeamProject(projectName, address, port);
	}
}
