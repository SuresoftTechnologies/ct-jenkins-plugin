package com.codescroll.plugins.controllertester.model;

import java.io.IOException;
import java.util.List;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.command.CommandHandler;

import hudson.FilePath;

public abstract class CTProject {

	protected final FilePath workspace;
	protected final String projectName;
	protected CommandHandler commandHandler;
	
	protected CTProject(FilePath workspace, String projectName) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.commandHandler = new CommandHandler(workspace, projectName);
	}

	/**
	 * 프로젝트 가져오기 커맨드를 반환한다.
	 */
	public abstract Command getImportProjectCommand();
	
	public CommandHandler getCommandHandler() {
		return commandHandler;
	}
	
	/**
	 * 프로젝트의 소스코드 파일 목록을 반환한다. 
	 */
	public abstract List<FilePath> getImportedSourceFiles();
	public abstract FilePath getImportedSourcePath() throws IOException, InterruptedException;
	
	public String getProjectName() {
		return projectName;
	}
	
	public static CTProject create(FilePath workspace, String localProjectPath, String localProjectMappingFilePath) throws IOException, InterruptedException {
		if (localProjectMappingFilePath.isBlank()) {			
			return new GeneralProject(workspace, localProjectPath);
		}
		return new GeneralProject(workspace, localProjectPath, localProjectMappingFilePath);
	}
	
	public static CTProject create(FilePath workspace, String projectName, String address, String port) {
		return new TeamProject(workspace, projectName, address, port);
	}
}
