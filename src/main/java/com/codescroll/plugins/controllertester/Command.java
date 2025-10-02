package com.codescroll.plugins.controllertester;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;
import jenkins.util.SystemProperties;

public interface Command {
	
	abstract ArgumentListBuilder getCommand(boolean isLinux);
	
	abstract String getErrorMessage();

	/**
	 * -c, --configure
	 */
	default ArgumentListBuilder getConfigurationCommandBuilder(boolean isLinux, FilePath workspace) {
		FilePath globalPath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL));

		ArgumentListBuilder cmd = getBaseCommandBuilder(isLinux).add(Const.CMD_G, globalPath.getRemote(), Const.CMD_C);

		return cmd;
	}

	/**
	 * -e, -execute
	 */
	default ArgumentListBuilder getExecutionCommandBuilder(boolean isLinux, FilePath workspace) {
		
		FilePath ctWorkspacePath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.CTWORKSPACE));
		FilePath globalPath = new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL));
		
		ArgumentListBuilder cmd = getBaseCommandBuilder(isLinux).add(Const.CMD_G, globalPath.getRemote(), Const.CMD_E,
				Const.CMD_W, ctWorkspacePath.getRemote());

		return cmd;
	}
	
	private ArgumentListBuilder getBaseCommandBuilder(boolean isLinux) {
		ArgumentListBuilder cmd;
		if (isLinux) {			
			cmd = new ArgumentListBuilder(Const.CMD_DOT_CSC);
		} else {			
			cmd = new ArgumentListBuilder(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC);
		}
		
		String systemLang = SystemProperties.getString(Const.USER_LANGUAGE, Const.EN);
		if (!systemLang.equals(Const.KO)) {
			cmd.add(Const.CMD_NL, Const.CMD_EN_US);
		}
		return cmd;
	}
	
	default String wrapSingleQuote(String text) {
		return String.join(Const.EMPTY, Const.SINGLE_QUOTE, text, Const.SINGLE_QUOTE);
	}
}
