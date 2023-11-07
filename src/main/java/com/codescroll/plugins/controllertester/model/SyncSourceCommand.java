package com.codescroll.plugins.controllertester.model;

import java.util.List;
import java.util.stream.Collectors;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.util.ArgumentListBuilder;

public class SyncSourceCommand implements Command {
	private PathProvider pathProvider;
	private String projectName;
	private List<String> addedFiles;
	private List<String> deletedFiles;

	public SyncSourceCommand(PathProvider pathProvider, String projectName, List<String> addedFiles, List<String> deletedFiles) {
		this.pathProvider = pathProvider;
		this.projectName = projectName;
		this.addedFiles = addedFiles;
		this.deletedFiles = deletedFiles;
	}
	
	@Override
	public ArgumentListBuilder getCommand() {
		ArgumentListBuilder cmd = pathProvider.getCommandBuilder();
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
