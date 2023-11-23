package com.codescroll.plugins.controllertester.model;

import java.util.List;

import com.codescroll.plugins.controllertester.CTProject;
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
	
	public Command getImportCommand(CTProject ctProject) {
		return ctProject.getImportProjectCommand();
	}
	
	public Command getSyncSourceCommand(List<String> addedList, List<String> deletedList) {
		return new SyncSourceCommand(workspace, projectName, addedList, deletedList);
	}
	
	public Command getIniExecutionCommand(EnvVars env, boolean selfHealing) {
		if (selfHealing) {
			ResourceFileUtil.writeIniInfo(getIniTemplateFile(), env, projectName, false, false);
			return new IniExecutionCommand(workspace, getIniTemplateFile());
		}
		ResourceFileUtil.writeIniInfo(getIniTemplateFile(), env, projectName, true, true);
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
