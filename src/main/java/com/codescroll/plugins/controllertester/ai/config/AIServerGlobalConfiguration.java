package com.codescroll.plugins.controllertester.ai.config;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.model.AbstractDescribableImpl;
import hudson.util.Secret;

public abstract class AIServerGlobalConfiguration extends AbstractDescribableImpl<AIServerGlobalConfiguration> {
	private final Secret apiKey;
	private final String baseUrl;
	private final String apiVersion;

	protected AIServerGlobalConfiguration(Secret apiKey, String baseUrl, String apiVersion) {
		this.apiKey = apiKey;
		this.baseUrl = baseUrl;
		this.apiVersion = apiVersion;
	}

	public abstract AIService getService();

	public Secret getApiKey() {
		return apiKey;
	}

	public String getBaseUrl() {
		return baseUrl;
	}

	public String getApiVersion() {
		return apiVersion;
	}
}
