package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class IniExecutionCommand implements Command {

	private FilePath workspace;
	private FilePath iniTemplateFile;
	
	public IniExecutionCommand(FilePath workspace, FilePath iniTemplateFile) {
		this.workspace = workspace;
		this.iniTemplateFile = iniTemplateFile;
	}
	
	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getCommandBuilder(isLinux, workspace);
		
		cmd.add(Const.CMD_INI, Const.CMD_O);
		cmd.addQuoted(iniTemplateFile.getRemote());
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to execute test";
	}
}
