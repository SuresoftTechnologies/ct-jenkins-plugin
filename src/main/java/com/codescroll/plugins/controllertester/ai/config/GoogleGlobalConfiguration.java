package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;
import hudson.util.Secret;

public class GoogleGlobalConfiguration extends AIServerGlobalConfiguration {
	@DataBoundConstructor
	public GoogleGlobalConfiguration(Secret apiKey) {
		super(apiKey);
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
