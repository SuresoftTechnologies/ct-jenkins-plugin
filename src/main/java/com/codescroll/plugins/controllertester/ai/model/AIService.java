package com.codescroll.plugins.controllertester.ai.model;

import java.util.List;

public enum AIService {
	ALIRA(List.of("ALiRA")), 
	OPENAI(List.of("gpt-5", "gpt-5-mini", "gpt-5-nano", "gpt-4.1", "gpt-4.1-mini", "gpt-4.1-nano", "gpt-4o",
			"gpt-4o-mini"));

	private List<String> models;

	AIService(List<String> models) {
		this.models = models;
	}
	
	public List<String> getModels() {
		return models;
	}
	
}
