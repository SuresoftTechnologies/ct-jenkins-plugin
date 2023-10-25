package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;

import hudson.EnvVars;
import hudson.util.ArgumentListBuilder;

public class IniExecutionCommand implements Command {

	public IniExecutionCommand(EnvVars env, String projectName, boolean analysis, boolean runTest) {
		ResourceFileUtil.writeIniInfo(env, projectName, analysis, runTest);
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = PathProvider.getInstance().getCommandBuilder();
		
		cmd.add(Const.CMD_INI, Const.CMD_O);
		cmd.addQuoted(PathProvider.getInstance().getIniTemplateFile().getRemote());
		
		// TODO --result-path
		// TODO self healing시 보고서 생성만 true로 해서 ini 재실행
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to execute test";
	}
}
