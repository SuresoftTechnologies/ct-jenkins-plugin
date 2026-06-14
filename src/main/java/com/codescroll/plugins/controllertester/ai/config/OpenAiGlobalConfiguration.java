package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;
import hudson.util.Secret;

public class OpenAiGlobalConfiguration extends AIServerGlobalConfiguration {
	@DataBoundConstructor
	public OpenAiGlobalConfiguration(Secret apiKey) {
		super(apiKey);
	}

	@Override
	public AIService getService() {
		return AIService.OPENAI;
	}

	@Extension
	public static class DescriptorImpl extends AIServerGlobalConfigurationDescriptor {
		@Override
		public AIService getService() {
			return AIService.OPENAI;
		}
	}
}
