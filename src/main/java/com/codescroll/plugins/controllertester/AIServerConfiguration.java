package com.codescroll.plugins.controllertester;

import org.apache.commons.lang.StringUtils;

import com.codescroll.plugins.controllertester.ai.config.AIServerGlobalConfiguration;
import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.util.Secret;

final class AIServerConfiguration {
	private final AIService service;
	private final String model;
	private final Secret apiKey;
	private final String baseUrl;
	private final String apiVersion;

	private AIServerConfiguration(AIService service, String model, Secret apiKey, String baseUrl, String apiVersion) {
		this.service = service;
		this.model = model;
		this.apiKey = apiKey;
		this.baseUrl = baseUrl;
		this.apiVersion = apiVersion;
	}

	static AIServerConfiguration resolve(CTBuildWrapper wrapper, CTBuildWrapper.DescriptorImpl descriptor) {
		if (!wrapper.isAiEnabled()) {
			return disabled();
		}

		if (StringUtils.isBlank(wrapper.getAiServiceOption())) {
			return disabled();
		}

		AIService service = resolveService(wrapper.getAiServiceOption());
		if (service == null) {
			return disabled();
		}

		AIServerGlobalConfiguration globalConfiguration = descriptor.findGlobalAiServerConfiguration(service)
				.orElse(null);
		if (globalConfiguration == null) {
			return new AIServerConfiguration(service, wrapper.getAiModel(), null, null, null);
		}

		return new AIServerConfiguration(service,
				wrapper.getAiModel(),
				globalConfiguration.getApiKey(),
				globalConfiguration.getBaseUrl(),
				globalConfiguration.getApiVersion());
	}

	private static AIServerConfiguration disabled() {
		return new AIServerConfiguration(null, null, null, null, null);
	}

	private static AIService resolveService(String serviceOption) {
		try {
			return AIService.valueOf(serviceOption);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	boolean isEnabled() {
		return service != null;
	}

	AIService getService() {
		return service;
	}

	String getModel() {
		return model;
	}

	String getApiKey() {
		return apiKey.getPlainText();
	}

	String getOptionalBaseUrl() {
		return StringUtils.isEmpty(baseUrl) ? null : baseUrl;
	}

	String getOptionalApiVersion() {
		return StringUtils.isEmpty(apiVersion) ? null : apiVersion;
	}

	String getValidationMessage() {
		if (StringUtils.isBlank(model)) {
			return Messages.AIServerConfiguration_MissingModel();
		}
		if (!hasApiKey()) {
			return Messages.AIServerConfiguration_MissingApiKey();
		}
		if (service.isBaseUrlRequired() && StringUtils.isEmpty(baseUrl)) {
			return Messages.AIServerConfiguration_MissingBaseUrl();
		}
		if (service.isApiVersionRequired() && StringUtils.isEmpty(apiVersion)) {
			return Messages.AIServerConfiguration_MissingApiVersion();
		}
		return null;
	}

	private boolean hasApiKey() {
		return apiKey != null && !apiKey.getPlainText().isEmpty();
	}
}
