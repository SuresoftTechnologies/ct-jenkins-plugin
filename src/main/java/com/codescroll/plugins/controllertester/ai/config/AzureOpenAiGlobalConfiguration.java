package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;
import hudson.util.Secret;

public class AzureOpenAiGlobalConfiguration extends AIServerGlobalConfiguration {
	@DataBoundConstructor
	public AzureOpenAiGlobalConfiguration(Secret apiKey, String baseUrl, String apiVersion) {
		super(apiKey, baseUrl, apiVersion);
	}

	@Override
	public AIService getService() {
		return AIService.AZURE_OPENAI;
	}

	@Extension
	public static class DescriptorImpl extends AIServerGlobalConfigurationDescriptor {
		@Override
		public AIService getService() {
			return AIService.AZURE_OPENAI;
		}
	}
}
