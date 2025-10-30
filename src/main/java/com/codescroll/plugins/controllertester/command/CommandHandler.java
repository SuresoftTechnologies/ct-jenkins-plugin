package com.codescroll.plugins.controllertester.command;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.model.MappingFile;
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
	
	public Command getImportGeneralProjectCommand(String projectPath, MappingFile localMappingFile) {
		if (localMappingFile.getTempMappingFilePath() == null) {			
			return new ImportGeneralProjectCommand(workspace, projectPath, StringUtils.EMPTY);
		} else {
			return new ImportGeneralProjectCommand(workspace, projectPath, localMappingFile.getTempMappingFilePath().getRemote());
		}
	}
	
	public Command getImportTeamProjectCommand(String address, String port) {
		return new ImportTeamProjectCommand(workspace, projectName, address, port);
	}
	
	public Command getSyncSourceCommand(List<String> addedList, List<String> deletedList) {
		return new SyncSourceCommand(workspace, projectName, addedList, deletedList);
	}
	
	public Command getIniExecutionCommand(IniOption iniOption) {
		ResourceFileUtil.writeIniInfo(getIniTemplateFile(), iniOption.envVars,
				iniOption.selfHealing ? getSelfHealedProjectName() : projectName, iniOption.synchronize,
				iniOption.analyze, iniOption.createTest, iniOption.testExecution);
		return new IniExecutionCommand(workspace, getIniTemplateFile());
	}
	
	public Command getSelfHealingCommand(String retryCount, boolean autoCommit) {
		return new SelfHealingCommand(workspace, projectName, retryCount, autoCommit);
	}
	
	public Command getAISelfHealingCommand(String retryCount) {
		return new AISelfHealingCommand(workspace, projectName, retryCount);
	}

	public Command getAITestCreationCommand(String coverageGoal, String retryCount, boolean forUntestedFunctions) {
		return new AITestCreationCommand(workspace, projectName, coverageGoal, retryCount, forUntestedFunctions);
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
	
	public static class IniOption {
		
		private EnvVars envVars = new EnvVars();
		private boolean selfHealing = false;
		private boolean synchronize = false;
		private boolean analyze = false;
		private boolean createTest = false;
		private boolean testExecution = false;
		
		public static IniOption getDefault() {
			return new IniOption();
		}
		
		public IniOption envVars(EnvVars envVars) {
			this.envVars = envVars;
			return this;
		}
		
		public IniOption selfHealing() {
			this.selfHealing = true;
			return this;
		}
		
		public IniOption synchronize() {
			this.synchronize = true;
			return this;
		}
		
		public IniOption analyze() {
			this.analyze = true;
			return this;
		}
		
		public IniOption createTest() {
			this.createTest = true;
			return this;
		}
		
		public IniOption testExecution() {
			this.testExecution = true;
			return this;
		}
		
		private IniOption() {}
	}
}
