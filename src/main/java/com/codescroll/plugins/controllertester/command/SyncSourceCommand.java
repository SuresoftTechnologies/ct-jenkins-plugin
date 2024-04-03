package com.codescroll.plugins.controllertester.command;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

class SyncSourceCommand implements Command {
	private static final String ADD_FILE = "added-files.txt";
	private static final String DELETE_FILE = "deleted-files.txt";
	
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
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_PROJECT);
		cmd.addQuoted(projectName);
		cmd.add(Const.CMD_SYNC_SOURCE);
		cmd.add(Const.CMD_O);
		
		String optionParam;
		
		if (addedFiles.isEmpty()) {
			String deleteFile = createFile(DELETE_FILE, deletedFiles);
			optionParam = String.join(Const.BLANK, 
					Const.CMD_DELETE_SOURCE, wrapSingleQuote(deleteFile));
		}
		else if (deletedFiles.isEmpty()) {
			String addFile = createFile(ADD_FILE, addedFiles);
			optionParam = String.join(Const.BLANK, 
					Const.CMD_ADD_SOURCE, wrapSingleQuote(addFile));
		}
		else {
			String addFile = createFile(ADD_FILE, addedFiles);
			String deleteFile = createFile(DELETE_FILE, deletedFiles);
			optionParam = String.join(Const.BLANK, 
					Const.CMD_ADD_SOURCE, wrapSingleQuote(addFile), 
					Const.CMD_DELETE_SOURCE, wrapSingleQuote(deleteFile));
		}
		
		cmd.addQuoted(optionParam);
		
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to synchronize source files";
	}
	
	private String createFile(String fileName, List<String> files) {
		FilePath filePath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.TEMP, fileName));
		
		try (OutputStream os = filePath.write()) {
			for (String file : files) {
				os.write(file.getBytes(StandardCharsets.UTF_8));
				os.write('\n'); //$NON-NLS-1$
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
		
		return filePath.getRemote();
	}
}
