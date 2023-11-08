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
			getTempProjectPath().mkdirs();
			getTempSourcesPath().mkdirs();
			getCtWorkspacePath().mkdirs();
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
	
	public FilePath getReportPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.REPORT));
	}
	
	public FilePath getTempProjectPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.TEMP, Const.PROJECT));
	}
	
	public FilePath getTempSourcesPath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.TEMP, Const.SOURCES));
	}
	
	public FilePath getCtWorkspacePath() {
		return new FilePath(workspace, String.join(Const.SEPARATOR, Const.CT, Const.CTWORKSPACE));
	}
}
