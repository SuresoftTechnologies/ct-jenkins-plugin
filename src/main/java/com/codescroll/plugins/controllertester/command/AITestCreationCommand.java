package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class AITestCreationCommand implements Command {

	private FilePath workspace;
	private String projectName;
	private String coverage;
	private String retryCount;
	private boolean forUntestedFunctions;
	
	public AITestCreationCommand(FilePath workspace, String projectName, String coverage, String retryCount,
			boolean forUntestedFunctions) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.coverage = coverage;
		this.retryCount = retryCount;
		this.forUntestedFunctions = forUntestedFunctions;
	}

	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getExecutionCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_PROJECT, projectName, Const.CMD_AI, Const.CMD_O);
		
		FilePath resultFilePath = new FilePath(workspace, Const.AI_RESULT);
		FilePath exportTestPath = new FilePath(workspace, Const.AI_TEST_CREATION_TEST_EXPORT_PATH);
		String functionScope = forUntestedFunctions ? Const.CMD_UNTESTED_FUNCTIONS : Const.CMD_ALL_FUNCTIONS;
		
		String optionParam = String.join(Const.BLANK, 
				Const.CMD_CREATE_CODEBASED_TESTS,
				functionScope,
				Const.CMD_STATEMENT_COVERAGE_GOAL, wrapSingleQuote(coverage),
				Const.CMD_MAX_RETRY_COUNT, wrapSingleQuote(retryCount), 
				Const.CMD_RESULT_FILE_PATH, wrapSingleQuote(resultFilePath.getRemote()),
				Const.CMD_EXPORT_TESTS, wrapSingleQuote(exportTestPath.getRemote()))
			.trim();
		
		cmd.add(optionParam);

		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to create code-based tests.";
	}
	
}
