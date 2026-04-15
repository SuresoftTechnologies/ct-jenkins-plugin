package com.codescroll.plugins.controllertester;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.StaplerRequest;
import org.kohsuke.stapler.interceptor.RequirePOST;

import com.codescroll.plugins.controllertester.ai.model.AIService;
import com.codescroll.plugins.controllertester.command.AIServerRegisterCommand;
import com.codescroll.plugins.controllertester.command.LicenseRegisterCommand;
import com.codescroll.plugins.controllertester.util.AIUtil;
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
import hudson.util.FormValidation;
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
	private String openAiModel;
	private String anthropicModel;
	private String googleModel;
	private String azureOpenAiModel;
	private String liteLlmModel;

	@DataBoundConstructor
	public CTBuildWrapper(String ctPath, String teamAddress, String teamPort, String licenseOption, String serverIp,
			String port, String aiServiceOption, String openAiModel, String anthropicModel, String googleModel,
			String azureOpenAiModel, String liteLlmModel) {
		this.ctPath = ctPath;
		this.teamAddress = Util.fixNull(teamAddress);
		this.teamPort = Util.fixNull(teamPort);
		this.licenseOption = Util.fixNull(licenseOption);
		this.serverIp = Util.fixNull(serverIp);
		this.port = Util.fixNull(port);
		this.aiServiceOption = Util.fixNull(aiServiceOption);
		this.openAiModel = Util.fixNull(openAiModel);
		this.anthropicModel = Util.fixNull(anthropicModel);
		this.googleModel = Util.fixNull(googleModel);
		this.azureOpenAiModel = Util.fixNull(azureOpenAiModel);
		this.liteLlmModel = Util.fixNull(liteLlmModel);

		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		globalDescriptor.setGlobal(ctPath, teamAddress, teamPort, licenseOption, serverIp, port, aiServiceOption,
				openAiModel, anthropicModel, googleModel, azureOpenAiModel, liteLlmModel);
	}

	public String getCtPath() { return ctPath; }
	public String getTeamAddress() { return teamAddress; }
	public String getTeamPort() { return teamPort; }
	public String getLicenseOption() { return licenseOption; }
	public String getServerIp() { return serverIp; }
	public String getPort() { return port; }
	public String getAiServiceOption() { return aiServiceOption; }
	public String getOpenAiModel() { return openAiModel; }
	public String getAnthropicModel() { return anthropicModel; }
	public String getGoogleModel() { return googleModel; }
	public String getAzureOpenAiModel() { return azureOpenAiModel; }
	public String getLiteLlmModel() { return liteLlmModel; }

	@Override
	public void setUp(Context context, Run<?, ?> build, FilePath workspace, Launcher launcher, TaskListener listener,
			EnvVars initialEnvironment) throws IOException, InterruptedException {	
		BaseWorkPath baseWorkPath = new BaseWorkPath(workspace);
		baseWorkPath.initWorkspace();
		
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
		
		// copy AI models
		new FilePath(baseWorkPath.getAiGlobalDataPath(), Const.MODELS)
				.copyFrom(new FilePath(globalDescriptor.findModelsPath(globalDescriptor.getGlobalCtPath()).toFile()));

		// register AI server
		String globalAiServiceOption = globalDescriptor.getGlobalAiServiceOption();
		if (globalAiServiceOption != null) {
			switch (AIService.valueOf(globalAiServiceOption)) {
			case LITELLM: {
				Secret liteLlmKey = globalDescriptor.getGlobalLiteLlmKey();
				String liteLlmBaseUrl = globalDescriptor.getGlobalLiteLlmBaseUrl();
				if (!isKeySet(liteLlmKey)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API key is not configured.");
				} else if (StringUtils.isEmpty(liteLlmBaseUrl)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: Base URL is not configured.");
				} else {
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.LITELLM,
							globalDescriptor.getGlobalLiteLlmModel(),
							liteLlmKey.getPlainText(),
							liteLlmBaseUrl));
				}
				break;
			}
			case OPENAI: {
				Secret openAiKey = globalDescriptor.getGlobalOpenAiKey();
				if (!isKeySet(openAiKey)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API key is not configured.");
				} else {
					String openAiBaseUrl = globalDescriptor.getGlobalOpenAiBaseUrl();
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.OPENAI,
							globalDescriptor.getGlobalOpenAiModel(),
							openAiKey.getPlainText(),
							StringUtils.isEmpty(openAiBaseUrl) ? null : openAiBaseUrl));
				}
				break;
			}
			case AZURE_OPENAI: {
				Secret azureKey = globalDescriptor.getGlobalAzureOpenAiKey();
				String azureBaseUrl = globalDescriptor.getGlobalAzureOpenAiBaseUrl();
				String azureApiVersion = globalDescriptor.getGlobalAzureOpenAiApiVersion();
				if (!isKeySet(azureKey)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API key is not configured.");
				} else if (StringUtils.isEmpty(azureBaseUrl)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: Base URL is not configured.");
				} else if (StringUtils.isEmpty(azureApiVersion)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API Version is not configured.");
				} else {
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.AZURE_OPENAI,
							globalDescriptor.getGlobalAzureOpenAiModel(),
							azureKey.getPlainText(),
							azureBaseUrl,
							azureApiVersion));
				}
				break;
			}
			case ANTHROPIC: {
				Secret anthropicKey = globalDescriptor.getGlobalAnthropicKey();
				if (!isKeySet(anthropicKey)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API key is not configured.");
				} else {
					String anthropicBaseUrl = globalDescriptor.getGlobalAnthropicBaseUrl();
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.ANTHROPIC,
							globalDescriptor.getGlobalAnthropicModel(),
							anthropicKey.getPlainText(),
							StringUtils.isEmpty(anthropicBaseUrl) ? null : anthropicBaseUrl));
				}
				break;
			}
			case GOOGLE: {
				Secret googleKey = globalDescriptor.getGlobalGoogleKey();
				if (!isKeySet(googleKey)) {
					listener.getLogger().println("[ALIRA AI] Skipping AI server registration: API key is not configured.");
				} else {
					String googleBaseUrl = globalDescriptor.getGlobalGoogleBaseUrl();
					commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.GOOGLE,
							globalDescriptor.getGlobalGoogleModel(),
							googleKey.getPlainText(),
							StringUtils.isEmpty(googleBaseUrl) ? null : googleBaseUrl));
				}
				break;
			}
			}
		}
	}

	private static boolean isKeySet(Secret key) {
		return key != null && !key.getPlainText().isEmpty();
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
		private String globalOpenAiModel;
		private Secret globalOpenAiKey;
		private String globalOpenAiBaseUrl;
		private String globalAnthropicModel;
		private Secret globalAnthropicKey;
		private String globalAnthropicBaseUrl;
		private String globalGoogleModel;
		private Secret globalGoogleKey;
		private String globalGoogleBaseUrl;
		private String globalAzureOpenAiModel;
		private Secret globalAzureOpenAiKey;
		private String globalAzureOpenAiBaseUrl;
		private String globalAzureOpenAiApiVersion;
		private String globalLiteLlmModel;
		private Secret globalLiteLlmKey;
		private String globalLiteLlmBaseUrl;

		public DescriptorImpl() {
			load();
		}

		public void setGlobal(String globalCtPath, String globalTeamAddress, String globalTeamPort,
				String globalLicenseOption, String globalServerIp, String globalPort, String globalAiServiceOption,
				String globalOpenAiModel, String globalAnthropicModel, String globalGoogleModel,
				String globalAzureOpenAiModel, String globalLiteLlmModel) {
			this.globalCtPath = globalCtPath;
			this.globalTeamAddress = globalTeamAddress;
			this.globalTeamPort = globalTeamPort;
			this.globalLicenseOption = globalLicenseOption;
			this.globalServerIp = globalServerIp;
			this.globalPort = globalPort;
			this.globalAiServiceOption = globalAiServiceOption;
			this.globalOpenAiModel = globalOpenAiModel;
			this.globalAnthropicModel = globalAnthropicModel;
			this.globalGoogleModel = globalGoogleModel;
			this.globalAzureOpenAiModel = globalAzureOpenAiModel;
			this.globalLiteLlmModel = globalLiteLlmModel;
			save();
		}

		public String getGlobalCtPath() { return globalCtPath; }
		public String getGlobalTeamAddress() { return globalTeamAddress; }
		public String getGlobalTeamPort() { return globalTeamPort; }
		public String getGlobalLicenseOption() { return globalLicenseOption; }
		public String getGlobalServerIp() { return globalServerIp; }		
		public String getGlobalPort() { return globalPort; }
		public String getGlobalAiServiceOption() { return globalAiServiceOption; }
		public String getGlobalOpenAiModel() { return globalOpenAiModel; }
		public Secret getGlobalOpenAiKey() { return globalOpenAiKey; }
		public String getGlobalOpenAiBaseUrl() { return globalOpenAiBaseUrl; }
		public String getGlobalAnthropicModel() { return globalAnthropicModel; }
		public Secret getGlobalAnthropicKey() { return globalAnthropicKey; }
		public String getGlobalAnthropicBaseUrl() { return globalAnthropicBaseUrl; }
		public String getGlobalGoogleModel() { return globalGoogleModel; }
		public Secret getGlobalGoogleKey() { return globalGoogleKey; }
		public String getGlobalGoogleBaseUrl() { return globalGoogleBaseUrl; }
		public String getGlobalAzureOpenAiModel() { return globalAzureOpenAiModel; }
		public Secret getGlobalAzureOpenAiKey() { return globalAzureOpenAiKey; }
		public String getGlobalAzureOpenAiBaseUrl() { return globalAzureOpenAiBaseUrl; }
		public String getGlobalAzureOpenAiApiVersion() { return globalAzureOpenAiApiVersion; }
		public String getGlobalLiteLlmModel() { return globalLiteLlmModel; }
		public Secret getGlobalLiteLlmKey() { return globalLiteLlmKey; }
		public String getGlobalLiteLlmBaseUrl() { return globalLiteLlmBaseUrl; }

		@Override
		public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
			globalCtPath = json.getString("globalCtPath");
			globalTeamAddress = json.has("globalTeamAddress") ? json.getString("globalTeamAddress") : null;
			globalTeamPort = json.has("globalTeamPort") ? json.getString("globalTeamPort") : null;
			globalServerIp = json.has("globalServerIp") ? json.getString("globalServerIp") : null;
			globalPort = json.has("globalPort") ? json.getString("globalPort") : null;
			globalLicenseOption= json.has("globalLicenseOption") ? json.getString("globalLicenseOption") : "NODELOCKED";
			globalAiServiceOption = json.has("globalAiServiceOption") ? json.getString("globalAiServiceOption") : "OPENAI";
			globalOpenAiModel = json.has("globalOpenAiModel") ? json.getString("globalOpenAiModel") : null;
			globalOpenAiKey = Secret.fromString(json.optString("globalOpenAiKey"));
			globalOpenAiBaseUrl = json.has("globalOpenAiBaseUrl") ? json.getString("globalOpenAiBaseUrl") : null;
			globalAnthropicModel = json.has("globalAnthropicModel") ? json.getString("globalAnthropicModel") : null;
			globalAnthropicKey = Secret.fromString(json.optString("globalAnthropicKey"));
			globalAnthropicBaseUrl = json.has("globalAnthropicBaseUrl") ? json.getString("globalAnthropicBaseUrl") : null;
			globalGoogleModel = json.has("globalGoogleModel") ? json.getString("globalGoogleModel") : null;
			globalGoogleKey = Secret.fromString(json.optString("globalGoogleKey"));
			globalGoogleBaseUrl = json.has("globalGoogleBaseUrl") ? json.getString("globalGoogleBaseUrl") : null;
			globalAzureOpenAiModel = json.has("globalAzureOpenAiModel") ? json.getString("globalAzureOpenAiModel") : null;
			globalAzureOpenAiKey = Secret.fromString(json.optString("globalAzureOpenAiKey"));
			globalAzureOpenAiBaseUrl = json.has("globalAzureOpenAiBaseUrl") ? json.getString("globalAzureOpenAiBaseUrl") : null;
			globalAzureOpenAiApiVersion = json.has("globalAzureOpenAiApiVersion") ? json.getString("globalAzureOpenAiApiVersion") : null;
			globalLiteLlmModel = json.has("globalLiteLlmModel") ? json.getString("globalLiteLlmModel") : null;
			globalLiteLlmKey = Secret.fromString(json.optString("globalLiteLlmKey"));
			globalLiteLlmBaseUrl = json.has("globalLiteLlmBaseUrl") ? json.getString("globalLiteLlmBaseUrl") : null;
			save();
			return super.configure(req, json);
		}
		
		/**
		 * 전역 설정용
		 */
		public ListBoxModel doFillGlobalOpenAiModelItems(@QueryParameter String globalCtPath) {
			return doFillOpenAiModelItems(globalCtPath);
		}
		
		public ListBoxModel doFillOpenAiModelItems(@QueryParameter String ctPath) {
			return getAIModelListItems(ctPath, AIService.OPENAI);
		}
		
		public ListBoxModel doFillGlobalAnthropicModelItems(@QueryParameter String globalCtPath) {
			return doFillAnthropicModelItems(globalCtPath);
		}

		public ListBoxModel doFillAnthropicModelItems(@QueryParameter String ctPath) {
			return getAIModelListItems(ctPath, AIService.ANTHROPIC);
		}

		public ListBoxModel doFillGlobalGoogleModelItems(@QueryParameter String globalCtPath) {
			return doFillGoogleModelItems(globalCtPath);
		}

		public ListBoxModel doFillGoogleModelItems(@QueryParameter String ctPath) {
			return getAIModelListItems(ctPath, AIService.GOOGLE);
		}
		
		public ListBoxModel doFillGlobalAzureOpenAiModelItems(@QueryParameter String globalCtPath) {
			return doFillAzureOpenAiModelItems(globalCtPath);
		}
		
		public ListBoxModel doFillAzureOpenAiModelItems(@QueryParameter String ctPath) {
			return getAIModelListItems(ctPath, AIService.AZURE_OPENAI);
		}

		@RequirePOST
		public FormValidation doCheckGlobalLiteLlmBaseUrl(@QueryParameter String globalLiteLlmBaseUrl) {
			if (globalLiteLlmBaseUrl.isEmpty()) {
				return FormValidation.error(Messages.CTBuildWrapper_DescriptorImpl_errors_missingBaseUrl());
			}
			return FormValidation.ok();
		}

		@RequirePOST
		public FormValidation doCheckGlobalAzureOpenAiBaseUrl(@QueryParameter String globalAzureOpenAiBaseUrl) {
			if (globalAzureOpenAiBaseUrl.isEmpty()) {
				return FormValidation.error(Messages.CTBuildWrapper_DescriptorImpl_errors_missingBaseUrl());
			}
			return FormValidation.ok();
		}

		@RequirePOST
		public FormValidation doCheckGlobalAzureOpenAiApiVersion(@QueryParameter String globalAzureOpenAiApiVersion) {
			if (globalAzureOpenAiApiVersion.isEmpty()) {
				return FormValidation.error(Messages.CTBuildWrapper_DescriptorImpl_errors_missingApiVersion());
			}
			return FormValidation.ok();
		}

		private ListBoxModel getAIModelListItems(String ctPath, AIService aiService) {
			ListBoxModel items = new ListBoxModel();

			try {
				Path modelsFilePath = findModelsPath(ctPath);

				Map<AIService, List<String>> serviceModelMap = AIUtil.parse(modelsFilePath);
				if (serviceModelMap == null || !serviceModelMap.containsKey(aiService)) {
					items.add(Messages.CTBuildWrapper_NotSupportedAISetting(), StringUtils.EMPTY);
					return items;
				}
				for (String model : serviceModelMap.get(aiService)) {
					items.add(model);
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			return items;
		}

		/**
		 * Windows/Linux별 전역 경로 우선 탐색 
		 * -> 없으면 설치 경로 하위 ai 플러그인/config 하위 탐색
		 * 
		 * @throws IOException
		 */
		private Path findModelsPath(String ctPath) throws IOException {
			Path globalModelsPath = Const.getCtGlobalAiModelsPath(ctPath);
			if (globalModelsPath.toFile().exists()) {
				return globalModelsPath;
			}

			// 전역 경로에 models 파일이 없는 경우, 설치 경로 하위에서 탐색
			Path pluginsDir = Paths.get(ctPath, "plugins");

			if (!pluginsDir.toFile().exists()) {
				return null;
			}

			try (DirectoryStream<Path> stream = Files.newDirectoryStream(pluginsDir, "com.codescroll.ai_*")) {
				for (Path aiPluginDir : stream) {
					// plugins/com.codescroll.ai_<version>/config/models
					return aiPluginDir.resolve("config").resolve("models");
				}
			}

			return null;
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
