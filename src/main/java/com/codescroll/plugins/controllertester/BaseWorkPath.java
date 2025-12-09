package com.codescroll.plugins.controllertester;

import java.io.IOException;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;

public class BaseWorkPath {
	private FilePath workspace;
	
	public BaseWorkPath(FilePath workspace) {
		this.workspace = workspace;
	}
	
	public void initWorkspace() {
		try {
			workspace.deleteRecursive();
			
			// create license path
			getFloatingLicensePath().mkdirs();
			
			// create ini, report, project, source, workspace path
			getIniPath().mkdirs();
			getReportPath().mkdirs();
			getTempSourcesPath().mkdirs();
			getCtWorkspacePath().mkdirs();
			getAiSelfHealingExportPath().mkdirs();
			getAiTestCreationExportPath().mkdirs();
			getAiGlobalDataPath().mkdirs();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
	}
	
	public FilePath getIniPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.INI));
	}
	
	public FilePath getFloatingLicensePath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL, Const.CODESCROLL, Const.LICENSE));
	}
	
	public FilePath getAiGlobalDataPath() {
		return new FilePath(workspace,
				String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL, Const.CODESCROLL, Const.ONE_ONE, Const.AI));
	}
	
	public FilePath getReportPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.REPORT));
	}
	
	public FilePath getTempSourcesPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.TEMP, Const.SOURCES));
	}
	
	public FilePath getCtWorkspacePath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.CTWORKSPACE));
	}
	
	public FilePath getAiSelfHealingExportPath() {
		return new FilePath(workspace, Const.AI_SELF_HEALING_TEST_EXPORT_PATH);
	}
	
	public FilePath getAiTestCreationExportPath() {
		return new FilePath(workspace, Const.AI_TEST_CREATION_TEST_EXPORT_PATH);
	}
}
