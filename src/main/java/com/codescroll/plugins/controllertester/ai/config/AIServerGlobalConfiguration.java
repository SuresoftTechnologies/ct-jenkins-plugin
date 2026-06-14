package com.codescroll.plugins.controllertester.ai.config;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.model.AbstractDescribableImpl;
import hudson.util.Secret;

public abstract class AIServerGlobalConfiguration extends AbstractDescribableImpl<AIServerGlobalConfiguration> {
	private final Secret apiKey;

	protected AIServerGlobalConfiguration(Secret apiKey) {
		this.apiKey = apiKey;
	}

	public abstract AIService getService();

	public Secret getApiKey() {
		return apiKey;
	}

	public String getIp() {
		return null;
	}

	public String getPort() {
		return null;
	}
}
