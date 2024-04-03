package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class ImportGeneralProjectCommand implements Command {

	private FilePath workspace;
	private String projectPath;
	
	public ImportGeneralProjectCommand(FilePath workspace, String projectPath) {
		this.workspace = workspace;
		this.projectPath = projectPath;
	}
	
	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_IMPORT, Const.CMD_O);

		String finalOption = String.join(Const.BLANK, 
				Const.CMD_PATH, wrapSingleQuote(projectPath), 
				Const.CMD_INCLUDE_SRC, 
				Const.CMD_INCLUDE_TCH);

		cmd.addQuoted(finalOption);

		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to import project";
	}

}
