package com.codescroll.plugins.controllertester.command;

import java.io.File;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class LicenseRegisterCommand implements Command {

	private FilePath workspace;
	private String optionParam;
	
	/**
	 * 플로팅 라이선스
	 */
	public LicenseRegisterCommand(FilePath workspace, String ip, String port) {
		this.workspace = workspace;
		// -O "--ip '%플로팅 라이선스 서버 IP%' --port '%플로팅 라이선스 서버 Port%'"
		this.optionParam = String
				.join(Const.BLANK, Const.CMD_IP, wrapSingleQuote(ip), Const.CMD_PORT, wrapSingleQuote(port)).trim();
	}
	
	/**
	 * 노드락 라이선스
	 */
	public LicenseRegisterCommand(FilePath workspace, File ctLicPath) {
		this.workspace = workspace;
		// -O "--lic-path '%설치 경로 하위의 노드락 라이선스 파일 경로%"
		this.optionParam = String.join(Const.BLANK, Const.CMD_LIC_PATH, wrapSingleQuote(ctLicPath.getAbsolutePath()))
				.trim();
	}
	
	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getConfigurationCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_LICENSE, Const.CMD_O, optionParam);
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to register license";
	}
	
}
