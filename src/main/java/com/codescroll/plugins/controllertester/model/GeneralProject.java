package com.codescroll.plugins.controllertester.model;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.jenkinsci.remoting.RoleChecker;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.PathFinder;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.remoting.VirtualChannel;

class GeneralProject extends CTProject {

	private static final String PROJECT_NAME = "PROJECT_NAME";
	private String localProjectPath;
	private String localMappingFilePath;
	
	public GeneralProject(FilePath workspace, String projectPath) throws IOException, InterruptedException {
		this(workspace, projectPath, Const.EMPTY);
	}
	
	public GeneralProject(FilePath workspace, String localProjectPath, String localMappingFilePath) throws IOException, InterruptedException {
		super(workspace, workspace.act(new GetProjectNameFromCtMacro(localProjectPath)));
		this.localProjectPath = localProjectPath;
		this.localMappingFilePath = localMappingFilePath;
	}
	
	@Override
	public Command getImportProjectCommand() {
		return getCommandHandler().getImportGeneralProjectCommand(localProjectPath, localMappingFilePath);
	}
	
	@Override
	public List<FilePath> getImportedSourceFiles() {
		try {
			FilePath importedSourcePath = getImportedSourcePath();
			return PathFinder.findSourceFilesIn(importedSourcePath);
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
		
		return Collections.emptyList();
	}
	
	public FilePath getImportedSourcePath() throws IOException, InterruptedException {
		FilePath importPath = new FilePath(workspace,
				String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL, Const.CODESCROLL, Const.ONE_ONE, Const.IMPORTED));
		return new FilePath(importPath.listDirectories().get(0), Const.SOURCES);
	}
	
	/**
	 * 마스터 노드에 설정된 프로젝트 경로의 ctMacro.json에서 프로젝트 이름을 반환한다. 
	 */
	private static class GetProjectNameFromCtMacro implements FileCallable<String> {

		private static final long serialVersionUID = 7734550998047863978L;
		private String localProjectPath;
		
		public GetProjectNameFromCtMacro(String localProjectPath) {
			this.localProjectPath = localProjectPath;
		}
		
		@Override
		public void checkRoles(RoleChecker checker) throws SecurityException {
			// do nothing
		}

		@Override
		public String invoke(File f, VirtualChannel channel) throws IOException, InterruptedException {
			Gson gson = new Gson();
			File ctMacro = new File(localProjectPath, Const.CTMACRO_JSON);
			
			try (Reader reader = new FileReader(ctMacro)) {
				JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
				return gson.fromJson(jsonObject.get(PROJECT_NAME), String.class);
			}
		}
	}
}
