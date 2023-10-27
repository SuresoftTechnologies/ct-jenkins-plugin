package com.codescroll.plugins.controllertester.model;

import com.codescroll.plugins.controllertester.CTProject;
import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.util.ArgumentListBuilder;

public class TeamProject extends CTProject {
	private String address;
	private String port;
	
	public TeamProject(String projectName, String address, String port) {
		this.projectName = projectName;
		this.address = address;
		this.port = port;
	}
	
	@Override
	public Command getImportProjectCommand() {
		return new Command() {
			@Override
			public String getErrorMessage() {
				return "Failed to import team project";
			}
			
			@Override
			public ArgumentListBuilder getCommand() {
				ArgumentListBuilder cmd = PathProvider.getInstance().getCommandBuilder();
				cmd.add(Const.CMD_IMPORT_TEAM_PROJECT);
				cmd.add(Const.CMD_O);
				
				String optionParam = String.join(Const.BLANK, 
						Const.CMD_PROJECT_NAME, wrapSingleQuote(projectName), 
						Const.CMD_ADDRESS, wrapSingleQuote(address), 
						Const.CMD_PORT, wrapSingleQuote(port));
				
				cmd.addQuoted(optionParam);
				
				return cmd;
			}
		};
	}
}
