package com.codescroll.plugins.controllertester.model;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;

class TeamProject extends CTProject {
	private String address;
	private String port;
	private boolean rtvTest;
	
	public TeamProject(FilePath workspace, String projectName, String address, String port, boolean rtvTest) {
		super(workspace, projectName);
		this.address = address;
		this.port = port;
		this.rtvTest = rtvTest;
	}
	
	@Override
	public Command getImportProjectCommand() {
		return getCommandHandler().getImportTeamProjectCommand(address, port, rtvTest);
	}
	
	@Override
	public List<FilePath> getImportedSourceFiles() {
		FilePath importedSourcePath = getImportedSourcePath(projectName);
		
		try {
			return importedSourcePath.listDirectories()
					.stream()
					.flatMap(d -> {
						try {
							return PathFinder.findSourceFilesIn(d).stream();
						} catch (IOException | InterruptedException e) {
							e.printStackTrace();
							return Stream.empty();
						}
					})
					.collect(Collectors.toList());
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
