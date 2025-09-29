package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class ImportGeneralProjectCommand implements Command {

	private FilePath workspace;
	private String projectPath;
	private String mappingFilePath;
	
	public ImportGeneralProjectCommand(FilePath workspace, String projectPath, String mappingFilePath) {
		this.workspace = workspace;
		this.projectPath = projectPath;
		this.mappingFilePath = mappingFilePath;
	}
	
	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getExecutionCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_IMPORT, Const.CMD_O);

		String finalOption = String.join(Const.BLANK, 
				Const.CMD_PATH, wrapSingleQuote(projectPath), 
				Const.CMD_INCLUDE_TCH);
		
		if (!mappingFilePath.isBlank()) {
			// mapping file 옵션이 있는 경우 소스 코드 포함해서 가져오지 않음
			finalOption = String.join(Const.BLANK, finalOption, Const.CMD_MAPPING_FILE_PATH, wrapSingleQuote(mappingFilePath));
		} else {
			// mapping file 옵션이 없는 경우 무조건 소스 코드 포함해서 가져오기
			finalOption = String.join(Const.BLANK, finalOption, Const.CMD_INCLUDE_SRC);
		}

		cmd.add(finalOption);

		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to import project";
	}

}
