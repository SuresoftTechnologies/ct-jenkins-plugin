package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class SelfHealingCommand implements Command {
	private FilePath workspace;
	private String projectName;
	private String retryCount;
	private boolean autoCommit;
	private String testEnvKind;

	public SelfHealingCommand(FilePath workspace, String projectName, String retryCount, boolean autoCommit, String testEnvKind) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.retryCount = retryCount;
		this.autoCommit = autoCommit;
		this.testEnvKind = testEnvKind;
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = getCommandBuilder(workspace);
		cmd.add(Const.CMD_PROJECT);
		cmd.addQuoted(projectName);
		cmd.add(Const.CMD_SELF_HEALING);
		cmd.add(Const.CMD_O);
		
		String optionParam = String.join(Const.BLANK, 
				Const.CMD_RETRY_COUNT, wrapSingleQuote(retryCount), 
				Const.CMD_RESULT_PATH, wrapSingleQuote(workspace.getRemote()),
				autoCommit ? Const.CMD_AUTO_COMMIT : Const.EMPTY, 
				Const.CMD_TEST_ENV_KIND, wrapSingleQuote(testEnvKind))
				.trim()
				.replace(String.join(Const.EMPTY, Const.BLANK, Const.BLANK), Const.BLANK);
		
		cmd.addQuoted(optionParam);
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to self healing";
	}
}
