package com.codescroll.plugins.controllertester;

import java.io.File;
import java.io.IOException;

import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.StaplerRequest;

import com.codescroll.plugins.controllertester.ai.model.AIService;
import com.codescroll.plugins.controllertester.command.AIServerRegisterCommand;
import com.codescroll.plugins.controllertester.command.LicenseRegisterCommand;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.EnvVars;
import hudson.Extension;
import hudson.FilePath;
import hudson.Launcher;
import hudson.Util;
import hudson.model.AbstractProject;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.tasks.BuildWrapperDescriptor;
import hudson.util.ListBoxModel;
import hudson.util.Secret;
import jenkins.tasks.SimpleBuildWrapper;
import net.sf.json.JSONObject;

public class CTBuildWrapper extends SimpleBuildWrapper {
	
	// Installed CT Path
	private String ctPath;
	
	// Team Information
	private String teamAddress;
	private String teamPort;
	
	// License Properties 
	private String licenseOption;
	
	// floating
	private String serverIp;
	private String port;
	
	// AI
	private String aiServiceOption;
	private String aliraIp;
	private String aliraPort;
	private String openAiModel;
	private Secret openAiKey;
	private String anthropicModel;
	private Secret anthropicKey;
	private String googleModel;
	private Secret googleKey;

	@DataBoundConstructor
	public CTBuildWrapper(String ctPath, String teamAddress, String teamPort, String licenseOption, String serverIp,
			String port, String aiServiceOption, String aliraIp, String aliraPort, String openAiModel, Secret openAiKey,
			String anthropicModel, Secret anthropicKey, String googleModel, Secret googleKey) {
		this.ctPath = ctPath;
		this.teamAddress = Util.fixNull(teamAddress);
		this.teamPort = Util.fixNull(teamPort);
		this.licenseOption = Util.fixNull(licenseOption);
		this.serverIp = Util.fixNull(serverIp);
		this.port = Util.fixNull(port);
		this.aiServiceOption = Util.fixNull(aiServiceOption);
		this.aliraIp = Util.fixNull(aliraIp);
		this.aliraPort = Util.fixNull(aliraPort);
		this.openAiModel = Util.fixNull(openAiModel);
		this.openAiKey = openAiKey;
		this.anthropicModel = Util.fixNull(anthropicModel);
		this.anthropicKey = anthropicKey;
		this.googleModel = Util.fixNull(googleModel);
		this.googleKey = googleKey;

		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		globalDescriptor.setGlobal(ctPath, teamAddress, teamPort, licenseOption, serverIp, port, aiServiceOption,
				aliraIp, aliraPort, openAiModel, openAiKey, anthropicModel, anthropicKey, googleModel, googleKey);
	}

	public String getCtPath() { return ctPath; }
	public String getTeamAddress() { return teamAddress; }
	public String getTeamPort() { return teamPort; }
	public String getLicenseOption() { return licenseOption; }
	public String getServerIp() { return serverIp; }
	public String getPort() { return port; }
	public String getAiServiceOption() { return aiServiceOption; }
	public String getAliraIp() { return aliraIp; }
	public String getAliraPort() { return aliraPort; }
	public String getOpenAiModel() { return openAiModel; }
	public Secret getOpenAiKey() { return openAiKey; }
	public String getAnthropicModel() { return anthropicModel; }
	public Secret getAnthropicKey() { return anthropicKey; }
	public String getGoogleModel() { return googleModel; }
	public Secret getGoogleKey() { return googleKey; }

	@Override
	public void setUp(Context context, Run<?, ?> build, FilePath workspace, Launcher launcher, TaskListener listener,
			EnvVars initialEnvironment) throws IOException, InterruptedException {	
		new BaseWorkPath(workspace).initWorkspace();
		
		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		
		context.env(Const.CTPATH, globalDescriptor.getGlobalCtPath());
		
		context.env(Const.TEAM_ADDRESS, globalDescriptor.getGlobalTeamAddress());
		context.env(Const.TEAM_PORT, globalDescriptor.getGlobalTeamPort());
		
		initialEnvironment.put(Const.CTPATH, globalDescriptor.getGlobalCtPath());
		CTCommandExecutor commandExecutor = new CTCommandExecutor(build, workspace, initialEnvironment, launcher, listener);
		
		// register license
		switch (globalDescriptor.getGlobalLicenseOption()) {
		case "FLOATING": {
			commandExecutor.execute(new LicenseRegisterCommand(workspace, globalDescriptor.getGlobalServerIp(),
					globalDescriptor.getGlobalPort()));
			break;
		}
		case "NODELOCKED": {
			File ctLicPath = new File(globalDescriptor.getGlobalCtPath(), Const.CT_LIC_PATH);
			if (!ctLicPath.exists()) {
				throw new IOException(
						"License file should be copied to CT installation path: " + ctLicPath.getAbsolutePath());
			}
			commandExecutor.execute(new LicenseRegisterCommand(workspace));
			break;
		}
		}
		
		// register AI server
		String globalAiServiceOption = globalDescriptor.getGlobalAiServiceOption();
		if (globalAiServiceOption != null) {			
			switch (AIService.valueOf(globalAiServiceOption)) {
			case ALIRA: {
				commandExecutor.execute(new AIServerRegisterCommand(workspace, globalDescriptor.getGlobalAliraIp(),
						globalDescriptor.getGlobalAliraPort()));
				break;
			}
			case OPENAI: {
				if (!globalDescriptor.getGlobalOpenAiKey().getPlainText().isEmpty()) {					
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.OPENAI,
							globalDescriptor.getGlobalOpenAiModel(),
							globalDescriptor.getGlobalOpenAiKey().getPlainText()));
				}
				break;
			}
			case ANTHROPIC: {
				if (!globalDescriptor.getGlobalAnthropicKey().getPlainText().isEmpty()) {
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.ANTHROPIC,
							globalDescriptor.getGlobalAnthropicModel(),
							globalDescriptor.getGlobalAnthropicKey().getPlainText()));
				}
				break;
			}
			case GOOGLE: {
				if (!globalDescriptor.getGlobalGoogleKey().getPlainText().isEmpty()) {
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.GOOGLE,
							globalDescriptor.getGlobalGoogleModel(),
							globalDescriptor.getGlobalGoogleKey().getPlainText()));
				}
				break;
			}
			}
		}
	}
	
	@Symbol("ctEnvironment")
	@Extension
	public static final class DescriptorImpl extends BuildWrapperDescriptor {

		// Installed CT Path
		private String globalCtPath;
		
		// Team Information
		private String globalTeamAddress;
		private String globalTeamPort;
		
		// License Properties 
		private String globalLicenseOption;
		private String globalServerIp;
		private String globalPort;
		
		// AI
		private String globalAiServiceOption;
		private String globalAliraIp;
		private String globalAliraPort;
		private String globalOpenAiModel;
		private Secret globalOpenAiKey;
		private String globalAnthropicModel;
		private Secret globalAnthropicKey;
		private String globalGoogleModel;
		private Secret globalGoogleKey;

		public DescriptorImpl() {
			load();
		}

		public void setGlobal(String globalCtPath, String globalTeamAddress, String globalTeamPort,
				String globalLicenseOption, String globalServerIp, String globalPort, String globalAiServiceOption,
				String globalAliraIp, String globalAliraPort, String globalOpenAiModel, Secret globalOpenAiKey,
				String globalAnthropicModel, Secret globalAnthropicKey, String globalGoogleModel,
				Secret globalGoogleKey) {
			this.globalCtPath = globalCtPath;
			this.globalTeamAddress = globalTeamAddress;
			this.globalTeamPort = globalTeamPort;
			this.globalLicenseOption = globalLicenseOption;
			this.globalServerIp = globalServerIp;
			this.globalPort = globalPort;
			this.globalAiServiceOption = globalAiServiceOption;
			this.globalAliraIp = globalAliraIp;
			this.globalAliraPort = globalAliraPort;
			this.globalOpenAiModel = globalOpenAiModel;
			this.globalOpenAiKey = globalOpenAiKey;
			this.globalAnthropicModel = globalAnthropicModel;
			this.globalAnthropicKey = globalAnthropicKey;
			this.globalGoogleModel = globalGoogleModel;
			this.globalGoogleKey = globalGoogleKey;
			save();
		}

		public String getGlobalCtPath() { return globalCtPath; }
		public String getGlobalTeamAddress() { return globalTeamAddress; }
		public String getGlobalTeamPort() { return globalTeamPort; }
		public String getGlobalLicenseOption() { return globalLicenseOption; }
		public String getGlobalServerIp() { return globalServerIp; }		
		public String getGlobalPort() { return globalPort; }
		public String getGlobalAiServiceOption() { return globalAiServiceOption; }
		public String getGlobalAliraIp() { return globalAliraIp; }
		public String getGlobalAliraPort() { return globalAliraPort; }
		public String getGlobalOpenAiModel() { return globalOpenAiModel; }
		public Secret getGlobalOpenAiKey() { return globalOpenAiKey; }
		public String getGlobalAnthropicModel() { return globalAnthropicModel; }
		public Secret getGlobalAnthropicKey() { return globalAnthropicKey; }
		public String getGlobalGoogleModel() { return globalGoogleModel; }
		public Secret getGlobalGoogleKey() { return globalGoogleKey; }

		@Override
		public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
			globalCtPath = json.getString("globalCtPath");
			globalTeamAddress = json.has("globalTeamAddress") ? json.getString("globalTeamAddress") : null;
			globalTeamPort = json.has("globalTeamPort") ? json.getString("globalTeamPort") : null;
			globalServerIp = json.has("globalServerIp") ? json.getString("globalServerIp") : null;
			globalPort = json.has("globalPort") ? json.getString("globalPort") : null;
			globalLicenseOption= json.has("globalLicenseOption") ? json.getString("globalLicenseOption") : "NODELOCKED";
			globalAiServiceOption = json.has("globalAiServiceOption") ? json.getString("globalAiServiceOption") : "ALIRA";
			globalAliraIp = json.has("globalAliraIp") ? json.getString("globalAliraIp") : null;
			globalAliraPort = json.has("globalAliraPort") ? json.getString("globalAliraPort") : null;
			globalOpenAiModel = json.has("globalOpenAiModel") ? json.getString("globalOpenAiModel") : null;
			globalOpenAiKey = json.has("globalOpenAiKey") ? Secret.decrypt(json.getString("globalOpenAiKey")) : null;
			globalAnthropicModel = json.has("globalAnthropicModel") ? json.getString("globalAnthropicModel") : null;
			globalAnthropicKey = json.has("globalAnthropicKey") ? Secret.decrypt(json.getString("globalAnthropicKey")) : null;
			globalGoogleModel = json.has("globalGoogleModel") ? json.getString("globalGoogleModel") : null;
			globalGoogleKey = json.has("globalGoogleKey") ? Secret.decrypt(json.getString("globalGoogleKey")) : null;
			save();
			return super.configure(req, json);
		}
		
		/**
		 * 전역 설정용
		 */
		public ListBoxModel doFillGlobalOpenAiModelItems() {
			return doFillOpenAiModelItems();
		}
		
		public ListBoxModel doFillOpenAiModelItems() {
			return getAIModelListItems(AIService.OPENAI);
		}
		
		public ListBoxModel doFillGlobalAnthropicModelItems() {
			return doFillAnthropicModelItems();
		}

		public ListBoxModel doFillAnthropicModelItems() {
			return getAIModelListItems(AIService.ANTHROPIC);
		}

		public ListBoxModel doFillGlobalGoogleModelItems() {
			return doFillGoogleModelItems();
		}

		public ListBoxModel doFillGoogleModelItems() {
			return getAIModelListItems(AIService.GOOGLE);
		}
		
		private ListBoxModel getAIModelListItems(AIService aiService) {
			ListBoxModel items = new ListBoxModel();
			for (String model : aiService.getModels()) {
				items.add(model);
			}
			return items;
		}

		@Override
		public boolean isApplicable(AbstractProject<?, ?> item) {
			return true;
		}
		
		@Override
		public String getDisplayName() {
			return "CT (Controller Tester) environment";
		}
	}
}
