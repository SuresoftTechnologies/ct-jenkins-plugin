package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class IniExecutionCommand implements Command {

	private FilePath workspace;
	private FilePath iniTemplateFile;
	
	public IniExecutionCommand(FilePath workspace, FilePath iniTemplateFile, EnvVars env, String projectName, boolean analysis, boolean runTest) {
		this.workspace = workspace;
		this.iniTemplateFile = iniTemplateFile;
		ResourceFileUtil.writeIniInfo(iniTemplateFile, env, projectName, analysis, runTest);
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = getCommandBuilder(workspace);
		
		cmd.add(Const.CMD_INI, Const.CMD_O);
		cmd.addQuoted(iniTemplateFile.getRemote());
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to execute test";
	}
}
