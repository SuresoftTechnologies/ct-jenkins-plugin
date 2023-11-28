package com.codescroll.plugins.controllertester;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;
import jenkins.util.SystemProperties;

public interface Command {
	
	abstract ArgumentListBuilder getCommand();
	
	abstract String getErrorMessage();

	default ArgumentListBuilder getCommandBuilder(FilePath workspace) {
		
		FilePath ctWorkspacePath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.CTWORKSPACE));
		FilePath globalPath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL));
		
		ArgumentListBuilder cmd = new ArgumentListBuilder(Const.CMD_CMD_EXE, Const.CMD_C);
		
		cmd.add(Const.CMD_CSC_EXE);
		
		String systemLang = SystemProperties.getString(Const.USER_LANGUAGE, Const.EN);
		if (!systemLang.equals(Const.KO)) {
			cmd.add(Const.CMD_NL, Const.CMD_EN_US);
		}
		
		cmd.add(Const.CMD_G);
		cmd.addQuoted(globalPath.getRemote());
		cmd.add(Const.CMD_E, Const.CMD_W);
		cmd.addQuoted(ctWorkspacePath.getRemote());
		
		return cmd;
	}
	
	default String wrapSingleQuote(String text) {
		return String.join(Const.EMPTY, Const.SINGLE_QUOTE, text, Const.SINGLE_QUOTE);
	}
}
