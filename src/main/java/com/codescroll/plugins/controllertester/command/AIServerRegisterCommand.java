package com.codescroll.plugins.controllertester.command;

import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.ai.model.AIService;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class AIServerRegisterCommand implements Command {

	private FilePath workspace;
	private String optionParam;
	
	/**
	 * ALiRA
	 */
	public AIServerRegisterCommand(FilePath workspace, String ip, String port) {
		this.workspace = workspace;
		// "--service 'alira' --model 'alira' --ip '%ALiRA 서버 IP%' --port '%ALiRA 서버 Port%'"
		this.optionParam = String.join(Const.BLANK, Const.CMD_SERVICE, wrapSingleQuote(AIService.ALIRA.name().toLowerCase()),
				Const.CMD_MODEL, wrapSingleQuote(AIService.ALIRA.name()), Const.CMD_IP, wrapSingleQuote(ip),
				Const.CMD_PORT, wrapSingleQuote(port)).trim();
	}
	
	/**
	 * OpenAI 외
	 */
	public AIServerRegisterCommand(FilePath workspace, AIService aiService, String model, String apiKey) {
		this.workspace = workspace;
		// "--service '%AI 서비스명%' --model '%AI 모델명%' --api-key '%API 키%'"
		this.optionParam = String.join(Const.BLANK, Const.CMD_SERVICE, wrapSingleQuote(aiService.name().toLowerCase()),
				Const.CMD_MODEL, wrapSingleQuote(model), Const.CMD_API_KEY, wrapSingleQuote(apiKey)).trim();
	}
	
	@Override
	public ArgumentListBuilder getCommand(boolean isLinux) {
		ArgumentListBuilder cmd = getConfigurationCommandBuilder(isLinux, workspace);
		cmd.add(Const.CMD_AI, Const.CMD_O);
		cmd.addMasked(optionParam);
		return cmd;
	}

	@Override
	public String getErrorMessage() {
		return "Failed to register AI server.";
	}
	
}
