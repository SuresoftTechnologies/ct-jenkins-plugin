package com.codescroll.plugins.controllertester.ai.model;

public enum AIService {
	LITELLM("LiteLLM", true, false),
	OPENAI("OpenAI", false, false),
	AZURE_OPENAI("Azure OpenAI", true, true),
	ANTHROPIC("Anthropic", false, false),
	GOOGLE("Google", false, false);

	private final String serviceName;
	private final boolean baseUrlRequired;
	private final boolean apiVersionRequired;

	AIService(String serviceName, boolean baseUrlRequired, boolean apiVersionRequired) {
		this.serviceName = serviceName;
		this.baseUrlRequired = baseUrlRequired;
		this.apiVersionRequired = apiVersionRequired;
	}

	/** CT CLI --service 인자에 전달할 값 */
	public String getServiceName() {
		return serviceName;
	}

	public boolean isBaseUrlRequired() {
		return baseUrlRequired;
	}

	public boolean isApiVersionRequired() {
		return apiVersionRequired;
	}
}
