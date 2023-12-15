package com.codescroll.plugins.controllertester.command;

import java.util.List;
import java.util.stream.Collectors;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class SyncSourceCommand implements Command {
	private FilePath workspace;
	private String projectName;
	private List<String> addedFiles;
	private List<String> deletedFiles;

	public SyncSourceCommand(FilePath workspace, String projectName, List<String> addedFiles, List<String> deletedFiles) {
		this.workspace = workspace;
		this.projectName = projectName;
		this.addedFiles = addedFiles;
		this.deletedFiles = deletedFiles;
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = getCommandBuilder(workspace);
		cmd.add(Const.CMD_PROJECT);
		cmd.addQuoted(projectName);
		cmd.add(Const.CMD_SYNC_SOURCE);
		cmd.add(Const.CMD_O);
		
		String addedFileString = addedFiles.stream().collect(Collectors.joining(Const.COMMA));
		String deletedFileString = deletedFiles.stream().collect(Collectors.joining(Const.COMMA));
		
		String optionParam;
		
		if (addedFiles.isEmpty()) {
			optionParam = String.join(Const.BLANK, 
					Const.CMD_DELETE_SOURCE, wrapSingleQuote(deletedFileString));
		}
		else if (deletedFiles.isEmpty()) {
			optionParam = String.join(Const.BLANK, 
					Const.CMD_ADD_SOURCE, wrapSingleQuote(addedFileString));
		}
		else {
			optionParam = String.join(Const.BLANK, 
					Const.CMD_ADD_SOURCE, wrapSingleQuote(addedFileString), 
					Const.CMD_DELETE_SOURCE, wrapSingleQuote(deletedFileString));
		}
		
		cmd.addQuoted(optionParam);
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to synchronize source files";
	}
}
