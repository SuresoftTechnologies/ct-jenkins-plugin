package com.codescroll.plugins.controllertester;

import java.io.IOException;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class PathProvider {

	private static final String CT = "ct";
	private static final String GLOBAL = "global";
	private static final String CODESCROLL = "CodeScroll";

	private static final String LICENSE = "license";
	
	private static final String ONE_ONE = "1.1";
	private static final String IMPORTED = "imported";
	private static final String TEAM = "team";
	private static final String PROJECTS = "projects";
	private static final String SOURCES = "sources";
	
	private static final String INI = "ini";
	private static final String SAMPLE_CLI_INI = "sample_cli.ini";
	
	private static final String REPORT = "report";
	
	private static final String CTWORKSPACE = "workspace";
	private static final String TEMP = "temp";
	private static final String PROJECT = "project";
	private static final String SELF_HEALING_SUFFIX = "_self-healing";
	
	private static final String CTMACRO_JSON = "ctmacro.json";
	
	private FilePath workspace;
	
	private static final PathProvider INSTANCE = new PathProvider();
	
	public static PathProvider getInstance() {
		return INSTANCE;
	}
	
	private PathProvider() {}
	
	void setWorkSpace(FilePath workspace) {
		this.workspace = workspace;
	}
	
	public FilePath getWorkspace() {
		return workspace;
	}
	
	public FilePath getGlobalPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, GLOBAL));
	}
	
	public FilePath getFloatingLicensePath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, GLOBAL, CODESCROLL, LICENSE));
	}
	
	public FilePath getImportedSourcePath() throws IOException, InterruptedException {
		FilePath importPath = new FilePath(workspace, String.join(Const.SEPARATOR, CT, GLOBAL, CODESCROLL, ONE_ONE, IMPORTED));
		return new FilePath(importPath.listDirectories().get(0), SOURCES);
	}
	
	public FilePath getImportedSourcePath(String projectName) {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, GLOBAL, CODESCROLL, 
				ONE_ONE, TEAM, PROJECTS, projectName, SOURCES));
	}
	
	public FilePath getSelfHealedProjectPath(String projectName) {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, CTWORKSPACE, getSelfHealedProjectName(projectName)));
	}
	
	public String getSelfHealedProjectName(String projectName) {
		return projectName + SELF_HEALING_SUFFIX;
	}
	
	public FilePath getIniPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, INI));
	}
	
	public FilePath getIniTemplateFile() {
		return new FilePath(PathProvider.getInstance().getIniPath(), SAMPLE_CLI_INI);
	}
	
	public FilePath getReportPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, REPORT));
	}
	
	public FilePath getTempProjectPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, TEMP, PROJECT));
	}
	
	public FilePath getCtMacroFilePath() {
		return new FilePath(getTempProjectPath(), CTMACRO_JSON);
	}
	
	public FilePath getTempSourcesPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, TEMP, SOURCES));
	}
	
	public FilePath getCtPath() {
		return new FilePath(workspace, CT);
	}
	
	public FilePath getCtWorkspacePath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, CT, CTWORKSPACE));
	}
	
	public ArgumentListBuilder getCommandBuilder() {
		ArgumentListBuilder cmd = new ArgumentListBuilder(Const.CMD_CMD_EXE, Const.CMD_C);
		
		cmd.add(Const.CMD_CSC_EXE, Const.CMD_G);
		cmd.addQuoted(getGlobalPath().getRemote());
		cmd.add(Const.CMD_E, Const.CMD_W);
		cmd.addQuoted(getCtWorkspacePath().getRemote());
		
		return cmd;
	}
}
