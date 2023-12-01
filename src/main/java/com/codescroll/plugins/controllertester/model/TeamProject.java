package com.codescroll.plugins.controllertester.model;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import com.codescroll.plugins.controllertester.CTProject;
import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class TeamProject extends CTProject {
	private String address;
	private String port;
	private boolean rtvTest;
	
	public TeamProject(FilePath workspace, String projectName, String address, String port, boolean rtvTest) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.address = address;
		this.port = port;
		this.rtvTest = rtvTest;
	}
	
	@Override
	public Command getImportProjectCommand() {
		return new Command() {
			@Override
			public String getErrorMessage() {
				return "Failed to import team project";
			}
			
			@Override
			public ArgumentListBuilder getCommand() {
				ArgumentListBuilder cmd = getCommandBuilder(workspace);
				cmd.add(Const.CMD_IMPORT_TEAM_PROJECT);
				cmd.add(Const.CMD_O);
				
				String optionParam = String.join(Const.BLANK, 
						Const.CMD_PROJECT_NAME, wrapSingleQuote(projectName), 
						Const.CMD_ADDRESS, wrapSingleQuote(address), 
						Const.CMD_PORT, wrapSingleQuote(port),
						Const.CMD_TEST_ENV_KIND, rtvTest ? wrapSingleQuote(Const.TEST_ENV_KIND_RTV_OR_TARGET) : wrapSingleQuote(Const.TEST_ENV_KIND_HOST),
						Const.CMD_RUN_WITH_COMMIT);
				
				cmd.addQuoted(optionParam);
				
				return cmd;
			}
		};
	}
	
	@Override
	public List<FilePath> getImportedSourceFiles() {
		FilePath importedSourcePath = getImportedSourcePath(projectName);
		
		try {
			return importedSourcePath.listDirectories()
					.stream()
					.flatMap(d -> { return PathFinder.findSourceFilesIn(d).stream(); })
					.toList();
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
			return Collections.emptyList();
		}
	}

	private FilePath getImportedSourcePath(String projectName) {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL, Const.CODESCROLL,
				Const.ONE_ONE, Const.TEAM, Const.PROJECTS, projectName, Const.SOURCES));
	}
}
