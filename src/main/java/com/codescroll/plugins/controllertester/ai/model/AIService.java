package com.codescroll.plugins.controllertester.ai.model;

public enum AIService {
	LITELLM("LiteLLM"),
	OPENAI("OpenAI"),
	AZURE_OPENAI("Azure OpenAI"),
	ANTHROPIC("Anthropic"),
	GOOGLE("Google");

	private final String serviceName;

	AIService(String serviceName) {
		this.serviceName = serviceName;
	}

	/** CT CLI --service 인자에 전달할 값 */
	public String getServiceName() {
		return serviceName;
	}
}
