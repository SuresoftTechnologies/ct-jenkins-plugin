package com.codescroll.plugins.controllertester.model;

import java.util.List;

public enum AIService {
	ALIRA(List.of("ALiRA")), 
	OPENAI(List.of("gpt-5", "gpt-5-nano", "gpt-4-mini", "gpt-4.1-2025-04-14", "gpt-4.1-mini-2025-04-14",
			"gpt-4.1-nano-2025-04-14", "gpt-4o-2024-11-20", "gpt-4o-mini-2024-07-18"));

	private List<String> models;

	AIService(List<String> models) {
		this.models = models;
	}
	
	public List<String> getModels() {
		return models;
	}
	
}
