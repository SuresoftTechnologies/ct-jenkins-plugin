package com.codescroll.plugins.controllertester.ai.model;

public enum AIService {
	ALIRA("ALiRA"),
	OPENAI("OpenAI"),
	ANTHROPIC("Anthropic"),
	GOOGLE("Google");

	private final String serviceName;

	AIService(String serviceName) {
		this.serviceName = serviceName;
	}

	/** Jenkins UI에 표시할 서비스 이름 */
	public String getServiceName() {
		return serviceName;
	}
}
