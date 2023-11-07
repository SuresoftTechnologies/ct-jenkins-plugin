package com.codescroll.plugins.controllertester.model;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import com.codescroll.plugins.controllertester.CTProject;
import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class TeamProject extends CTProject {
	private PathProvider pathProvider;
	private String address;
	private String port;
	
	public TeamProject(PathProvider pathProvider, String projectName, String address, String port) {
		this.pathProvider = pathProvider;
		this.projectName = projectName;
		this.address = address;
		this.port = port;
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
				ArgumentListBuilder cmd = pathProvider.getCommandBuilder();
				cmd.add(Const.CMD_IMPORT_TEAM_PROJECT);
				cmd.add(Const.CMD_O);
				
				String optionParam = String.join(Const.BLANK, 
						Const.CMD_PROJECT_NAME, wrapSingleQuote(projectName), 
						Const.CMD_ADDRESS, wrapSingleQuote(address), 
						Const.CMD_PORT, wrapSingleQuote(port));
				
				cmd.addQuoted(optionParam);
				
				return cmd;
			}
		};
	}
	
	@Override
	public List<FilePath> getImportedSourceFiles() {
		FilePath importedSourcePath = pathProvider.getImportedSourcePath(projectName);
		
		try {
			return importedSourcePath.listDirectories()
					.stream()
					.flatMap(d -> {
						try {
							return PathFinder.findSourceFilesIn(d).stream();
						} catch (IOException e) {
							e.printStackTrace();
							return Stream.empty();
						}
					})
					.toList();
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
			return Collections.emptyList();
		}
	}
}
