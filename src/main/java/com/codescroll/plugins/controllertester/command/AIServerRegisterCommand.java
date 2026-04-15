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
	 * 클라우드 서비스 (OpenAI, Anthropic, Google)
	 */
	public AIServerRegisterCommand(FilePath workspace, AIService aiService, String model, String apiKey) {
		// --ai -O "--service 'OpenAI' --model 'gpt-5' --api-key 'API_KEY'"
		this(workspace, aiService, model, apiKey, null, null);
	}
	
	/**
	 * Base URL이 필요한 서비스 (LiteLLM)
	 */
	public AIServerRegisterCommand(FilePath workspace, AIService aiService, String model, String apiKey, String baseUrl) {
		// --ai -O "--service 'LiteLLM' --model 'openai/gpt-4.1' --api-key 'API_KEY' --base-url 'http://...'"
		this(workspace, aiService, model, apiKey, baseUrl, null);
	}

	/**
	 * Base URL + API Version이 필요한 서비스 (Azure OpenAI)
	 */
	public AIServerRegisterCommand(FilePath workspace, AIService aiService, String model, String apiKey, String baseUrl, String apiVersion) {
		// --ai -O "--service 'Azure OpenAI' --model 'gpt-5-mini' --api-key 'API_KEY' --base-url 'https://...' --api-version '2024-xx-xx'"
		this.workspace = workspace;
		String param = String.join(Const.BLANK, Const.CMD_SERVICE, wrapSingleQuote(aiService.getServiceName()),
				Const.CMD_MODEL, wrapSingleQuote(model), Const.CMD_API_KEY, wrapSingleQuote(apiKey));
		if (baseUrl != null) {
			param = String.join(Const.BLANK, param, Const.CMD_BASE_URL, wrapSingleQuote(baseUrl));
		}
		if (apiVersion != null) {
			param = String.join(Const.BLANK, param, Const.CMD_API_VERSION, wrapSingleQuote(apiVersion));
		}
		this.optionParam = param;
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
