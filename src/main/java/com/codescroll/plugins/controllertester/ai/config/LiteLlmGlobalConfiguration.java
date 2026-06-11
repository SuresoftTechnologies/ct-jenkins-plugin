package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;
import hudson.util.Secret;

public class LiteLlmGlobalConfiguration extends AIServerGlobalConfiguration {
	@DataBoundConstructor
	public LiteLlmGlobalConfiguration(Secret apiKey, String baseUrl) {
		super(apiKey, baseUrl, null);
	}

	@Override
	public AIService getService() {
		return AIService.LITELLM;
	}

	@Extension
	public static class DescriptorImpl extends AIServerGlobalConfigurationDescriptor {
		@Override
		public AIService getService() {
			return AIService.LITELLM;
		}
	}
}
