package com.codescroll.plugins.controllertester;

import org.apache.commons.lang.StringUtils;

import com.codescroll.plugins.controllertester.ai.config.AIServerGlobalConfiguration;
import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.util.Secret;

final class AIServerConfiguration {
	private final AIService service;
	private final String model;
	private final Secret apiKey;
	private final String ip;
	private final String port;

	private AIServerConfiguration(AIService service, String model, Secret apiKey, String ip, String port) {
		this.service = service;
		this.model = model;
		this.apiKey = apiKey;
		this.ip = ip;
		this.port = port;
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
				globalConfiguration.getIp(),
				globalConfiguration.getPort());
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
		return service == AIService.ALIRA ? AIService.ALIRA.name() : model;
	}

	String getApiKey() {
		return apiKey.getPlainText();
	}

	String getIp() {
		return ip;
	}

	String getPort() {
		return port;
	}

	String getValidationMessage() {
		if (service == AIService.ALIRA) {
			if (StringUtils.isBlank(ip) || StringUtils.isBlank(port)) {
				return Messages.AIServerConfiguration_MissingServer();
			}
			return null;
		}
		if (StringUtils.isBlank(model)) {
			return Messages.AIServerConfiguration_MissingModel();
		}
		if (!hasApiKey()) {
			return Messages.AIServerConfiguration_MissingApiKey();
		}
		return null;
	}

	private boolean hasApiKey() {
		return apiKey != null && !apiKey.getPlainText().isEmpty();
	}
}
