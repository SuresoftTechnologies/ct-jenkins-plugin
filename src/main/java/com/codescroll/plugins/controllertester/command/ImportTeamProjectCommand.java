package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class ImportTeamProjectCommand implements Command {

	private String projectName;
	private FilePath workspace;
	private String address;
	private String port;
	private boolean rtvTest;
	
	public ImportTeamProjectCommand(FilePath workspace, String projectName, String address, String port, boolean rtvTest) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.address = address;
		this.port = port;
		this.rtvTest = rtvTest;
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = getCommandBuilder(workspace);
		cmd.add(Const.CMD_IMPORT_TEAM_PROJECT);
		cmd.add(Const.CMD_O);
		
		String optionParam = String.join(Const.BLANK, 
				Const.CMD_PROJECT_NAME, wrapSingleQuote(projectName), 
				Const.CMD_ADDRESS, wrapSingleQuote(address), 
				Const.CMD_PORT, wrapSingleQuote(port),
				Const.CMD_TEST_ENV_KIND, rtvTest ? wrapSingleQuote(Const.TEST_ENV_KIND_RTV_OR_TARGET) : wrapSingleQuote(Const.TEST_ENV_KIND_HOST),
				Const.CMD_RUN_WITH_COMMIT);
		
		cmd.addQuoted(optionParam);
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to import team project";
	}

}
