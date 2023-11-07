package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.util.ArgumentListBuilder;

public class SelfHealingCommand implements Command {
	private PathProvider pathProvider;
	private String projectName;
	private String retryCount;
	private boolean autoCommit;
	private String testEnvKind;

	public SelfHealingCommand(PathProvider pathProvider, String projectName, String retryCount, boolean autoCommit, String testEnvKind) {
		this.pathProvider = pathProvider;
		this.projectName = projectName;
		this.retryCount = retryCount;
		this.autoCommit = autoCommit;
		this.testEnvKind = testEnvKind;
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = pathProvider.getCommandBuilder();
		cmd.add(Const.CMD_PROJECT);
		cmd.addQuoted(projectName);
		cmd.add(Const.CMD_SELF_HEALING);
		cmd.add(Const.CMD_O);
		
		String optionParam = String.join(Const.BLANK, 
				Const.CMD_RETRY_COUNT, wrapSingleQuote(retryCount), 
				Const.CMD_RESULT_PATH, wrapSingleQuote(pathProvider.getWorkspace().getRemote()),
				autoCommit ? Const.CMD_AUTO_COMMIT : Const.EMPTY)
				.trim();
		
		cmd.addQuoted(optionParam);
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to self healing";
	}
}
