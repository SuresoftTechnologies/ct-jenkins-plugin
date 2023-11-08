package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.util.List;

import com.codescroll.plugins.controllertester.model.GeneralProject;
import com.codescroll.plugins.controllertester.model.TeamProject;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;

public abstract class CTProject {

	protected String projectName;
	protected FilePath workspace;
	
	/**
	 * 프로젝트 가져오기 커맨드를 반환한다.
	 */
	public abstract Command getImportProjectCommand();
	
	/**
	 * 프로젝트의 소스코드 파일 목록을 반환한다. 
	 */
	public abstract List<FilePath> getImportedSourceFiles();
	
	public String getProjectName() {
		return projectName;
	}
	
	public static CTProject create(FilePath workspace, String localProjectPath) throws IOException, InterruptedException {
		return new GeneralProject(workspace, localProjectPath);
	}
	
	public static CTProject create(FilePath workspace, String projectName, String address, String port) {
		return new TeamProject(workspace, projectName, address, port);
	}
}
