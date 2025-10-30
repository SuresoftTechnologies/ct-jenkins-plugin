package com.codescroll.plugins.controllertester.buildoption;

import java.io.IOException;
import java.util.Map;

import com.codescroll.plugins.controllertester.CTCommandExecutor;
import com.codescroll.plugins.controllertester.model.CTProject;

public interface IBuildOption {
	
	/**
	 * @return 옵션 활성화 여부
	 */
	boolean isEnabled();

	/**
	 * 옵션 활성화 시 수행할 작업
	 * @param commandExecutor
	 * @param ctProject
	 * @param options
	 * @throws IOException
	 * @throws InterruptedException
	 */
	void perform(CTCommandExecutor commandExecutor, CTProject ctProject, Map<Class<? extends IBuildOption>, IBuildOption> options) throws IOException, InterruptedException;
}
