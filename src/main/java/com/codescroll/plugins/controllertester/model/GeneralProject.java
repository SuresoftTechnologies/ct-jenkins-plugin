package com.codescroll.plugins.controllertester.model;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.jenkinsci.remoting.RoleChecker;
import org.json.simple.JSONObject;

import com.codescroll.plugins.controllertester.CTProject;
import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.JsonUtil;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.remoting.VirtualChannel;
import hudson.util.ArgumentListBuilder;

public class GeneralProject extends CTProject {

	private static final String PROJECT_NAME = "PROJECT_NAME";
	
	public GeneralProject(FilePath workspace, String localProjectPath) throws IOException, InterruptedException {
		this.workspace = workspace;
		FilePath tempProjectPath = getTempProjectPath();
		copyProject(tempProjectPath, localProjectPath);
		this.projectName = getProjectNameFromCtMacro();
	}
	
	@Override
	public Command getImportProjectCommand() {
		return new Command() {
			
			@Override
			public String getErrorMessage() {
				return "Failed to import project";
			}
			
			@Override
			public ArgumentListBuilder getCommand() {
				ArgumentListBuilder cmd = getCommandBuilder(workspace);
				cmd.add(Const.CMD_IMPORT, Const.CMD_O);

				String pathOption = getTempProjectPath().getRemote();
				String finalOption = String.join(Const.BLANK, 
						Const.CMD_PATH, wrapSingleQuote(pathOption), 
						Const.CMD_INCLUDE_SRC, 
						Const.CMD_INCLUDE_TCH);

				cmd.addQuoted(finalOption);

				return cmd;
			}
		};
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
	
	private void copyProject(FilePath tempProjectPath, String localProjectPath) throws IOException, InterruptedException {
		
		tempProjectPath.act(new RemoteFileCallable(localProjectPath));
		
	}
	
	private FilePath getTempProjectPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.TEMP, Const.PROJECT));
	}
	
	private String getProjectNameFromCtMacro() {
		
		FilePath macroFilePath = new FilePath(getTempProjectPath(), Const.CTMACRO_JSON);
		JSONObject json = JsonUtil.readJsonObject(macroFilePath);
		
		return (String) json.get(PROJECT_NAME);
		
	}
	
	private static final class RemoteFileCallable implements FileCallable<Void> {

		private static final long serialVersionUID = 1L;
		private final String source;
		
		public RemoteFileCallable(String source) {
			this.source = source;
		}

		@Override
		public Void invoke(File f, VirtualChannel channel) throws IOException, InterruptedException {
			
			FilePath tempProjectPath = new FilePath(f);
			FilePath sourcePath = new FilePath(new File(source));
			sourcePath.copyRecursiveTo(tempProjectPath);
			
			return null;
		}
		
		@Override
		public void checkRoles(RoleChecker checker) throws SecurityException { /* Do not need */ }
		
	}
}
