package com.codescroll.plugins.controllertester.ai.config;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.ai.model.AIService;

import hudson.Extension;

public class AliraGlobalConfiguration extends AIServerGlobalConfiguration {
	private final String ip;
	private final String port;

	@DataBoundConstructor
	public AliraGlobalConfiguration(String ip, String port) {
		super(null);
		this.ip = ip;
		this.port = port;
	}

	@Override
	public AIService getService() {
		return AIService.ALIRA;
	}

	@Override
	public String getIp() {
		return ip;
	}

	@Override
	public String getPort() {
		return port;
	}

	@Extension
	public static class DescriptorImpl extends AIServerGlobalConfigurationDescriptor {
		@Override
		public AIService getService() {
			return AIService.ALIRA;
		}
	}
}
