package com.codescroll.plugins.controllertester.command;

import java.util.List;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;

import hudson.EnvVars;
import hudson.FilePath;

public class CommandHandler {

	public static final String SELF_HEALING_SUFFIX = "_self-healing";
	
	private FilePath workspace;
	private String projectName;
	
	public CommandHandler(FilePath workspace, String projectName) {
		this.workspace = workspace;
		this.projectName = projectName;
	}
	
	public Command getImportGeneralProjectCommand(String projectPath) {
		return new ImportGeneralProjectCommand(workspace, projectPath);
	}
	
	public Command getImportTeamProjectCommand(String address, String port, boolean rtvTest) {
		return new ImportTeamProjectCommand(workspace, projectName, address, port, rtvTest);
	}
	
	public Command getSyncSourceCommand(List<String> addedList, List<String> deletedList) {
		return new SyncSourceCommand(workspace, projectName, addedList, deletedList);
	}
	
	public Command getIniExecutionCommand(EnvVars env, boolean selfHealing, boolean testExecution) {
		ResourceFileUtil.writeIniInfo(getIniTemplateFile(), env, selfHealing ? getSelfHealedProjectName() : projectName, testExecution);
		return new IniExecutionCommand(workspace, getIniTemplateFile());
	}
	
	public Command getSelfHealingCommand(String retryCount, boolean autoCommit, String testEnvKind) {
		return new SelfHealingCommand(workspace, projectName, retryCount, autoCommit, testEnvKind);
	}
	
	public FilePath getSelfHealedProjectPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.CTWORKSPACE, getSelfHealedProjectName()));
	}
	
	private FilePath getIniTemplateFile() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.INI, Const.SAMPLE_CLI_INI));
	}
	
	private String getSelfHealedProjectName() {
		return projectName + SELF_HEALING_SUFFIX;
	}
}
