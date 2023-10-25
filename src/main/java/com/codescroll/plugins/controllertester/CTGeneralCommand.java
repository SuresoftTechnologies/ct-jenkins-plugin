package com.codescroll.plugins.controllertester;

import java.io.IOException;

import com.codescroll.plugins.controllertester.util.PathProvider;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class CTGeneralCommand extends CTCommand {
	
	private PathProvider pathProvider;
	private FilePath projectPath;
	
	protected CTGeneralCommand(PathProvider pathProvider) {
		this.pathProvider = pathProvider;
	}
	
	public PathProvider getPathProvider() {
		return pathProvider;
	}

	public FilePath getProjectPath() {
		return projectPath;
	}

	private ArgumentListBuilder basicCommand() {
		ArgumentListBuilder cmd = new ArgumentListBuilder(CMD_CMD_EXE, CMD_C);
		
		cmd.add(CMD_CSC_EXE, CMD_G);
		cmd.addQuoted(pathProvider.getGlobalPath().getRemote());
		cmd.add(CMD_E, CMD_W);
		cmd.addQuoted(pathProvider.getCtWorkspacePath().getRemote());
		
		return cmd;
	}
	
	@Override
	public ArgumentListBuilder importCommand() {
		ArgumentListBuilder cmd = basicCommand();
		cmd.add(CMD_IMPORT, CMD_O);
		
		String pathOption = String.join(PathProvider.NO_LENGTH, PathProvider.SINGLE_QUOTE, pathProvider.getTempProjectPath().getRemote(),
				PathProvider.SINGLE_QUOTE);
		String finalOption = String.join(PathProvider.BLANK, CMD_PATH, pathOption, CMD_INCLUDE_SRC, CMD_INCLUDE_TCH);
		cmd.addQuoted(finalOption);
		
		return cmd;
	}

	@Override
	public ArgumentListBuilder executeCommand() throws IOException, InterruptedException {
		ArgumentListBuilder cmd = basicCommand();
		
		cmd.add(CMD_INI, CMD_O);
		cmd.addQuoted(String.join(PathProvider.SEPARATOR, pathProvider.getIniPath().getRemote(), PathProvider.SAMPLE_CLI_INI));
		
		// TODO --result-path
		// TODO self healing시 보고서 생성만 true로 해서 ini 재실행
		// self healing
		// {workspace} 경로의 {project} 내 테스트를 self healing 한다.
		//csc.exe [-e] [-w {workspace}] [-p {project}] [--self-healing] [-O] "[(--retry '{retry-count}') (--similarity '{similarity}') (--auto-commit)]"
		
		return cmd;
	}

}
