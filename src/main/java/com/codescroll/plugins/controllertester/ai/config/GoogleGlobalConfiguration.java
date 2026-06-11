package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;
import hudson.util.Secret;

public class GoogleGlobalConfiguration extends AIServerGlobalConfiguration {
	@DataBoundConstructor
	public GoogleGlobalConfiguration(Secret apiKey, String baseUrl) {
		super(apiKey, baseUrl, null);
	}

	@Override
	public AIService getService() {
		return AIService.GOOGLE;
	}

	@Extension
	public static class DescriptorImpl extends AIServerGlobalConfigurationDescriptor {
		@Override
		public AIService getService() {
			return AIService.GOOGLE;
		}
	}
}
