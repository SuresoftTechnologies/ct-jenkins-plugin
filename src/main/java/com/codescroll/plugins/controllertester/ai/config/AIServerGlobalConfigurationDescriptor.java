package com.codescroll.plugins.controllertester.ai.config;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.model.Descriptor;

public abstract class AIServerGlobalConfigurationDescriptor extends Descriptor<AIServerGlobalConfiguration> {
	public abstract AIService getService();

	@Override
	public String getDisplayName() {
		return getService().getServiceName();
	}
}
