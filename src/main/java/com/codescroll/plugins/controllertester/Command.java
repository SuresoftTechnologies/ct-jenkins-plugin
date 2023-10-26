package com.codescroll.plugins.controllertester;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.util.ArgumentListBuilder;

public interface Command {

	abstract ArgumentListBuilder getCommand();
	
	abstract String getErrorMessage();
	
	default String wrapSingleQuote(String text) {
		return String.join(Const.EMPTY, Const.SINGLE_QUOTE, text, Const.SINGLE_QUOTE);
	}
}
