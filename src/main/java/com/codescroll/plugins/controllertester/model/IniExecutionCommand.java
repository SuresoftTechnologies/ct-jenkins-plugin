package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;

import hudson.EnvVars;
import hudson.util.ArgumentListBuilder;

public class IniExecutionCommand implements Command {
	
	private PathProvider pathProvider;

	public IniExecutionCommand(PathProvider pathProvider, EnvVars env, String projectName, boolean analysis, boolean runTest) {
		this.pathProvider = pathProvider;
		ResourceFileUtil.writeIniInfo(pathProvider, env, pathProvider.getSelfHealedProjectName(projectName), analysis, runTest);
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = pathProvider.getCommandBuilder();
		
		cmd.add(Const.CMD_INI, Const.CMD_O);
		cmd.addQuoted(pathProvider.getIniTemplateFile().getRemote());
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to execute test";
	}
}
