package com.codescroll.plugins.controllertester;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.StaplerRequest;

import com.codescroll.plugins.controllertester.ai.config.AIServerGlobalConfiguration;
import com.codescroll.plugins.controllertester.ai.config.AIServerGlobalConfigurationDescriptor;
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
import hudson.model.Descriptor;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.tasks.BuildWrapperDescriptor;
import hudson.util.ListBoxModel;
import jenkins.model.Jenkins;
import jenkins.tasks.SimpleBuildWrapper;
import net.sf.json.JSONObject;

public class CTBuildWrapper extends SimpleBuildWrapper {
	private String ctPath;
	private String teamAddress;
	private String teamPort;
	private String licenseOption;
	private String serverIp;
	private String port;
	private boolean aiEnabled;
	private String aiServiceOption;
	private String aiModel;

	@DataBoundConstructor
	public CTBuildWrapper(String ctPath, String teamAddress, String teamPort, String licenseOption, String serverIp,
			String port, boolean aiEnabled, String aiServiceOption, String aiModel) {
		this.ctPath = ctPath;
		this.teamAddress = Util.fixNull(teamAddress);
		this.teamPort = Util.fixNull(teamPort);
		this.licenseOption = Util.fixNull(licenseOption);
		this.serverIp = Util.fixNull(serverIp);
		this.port = Util.fixNull(port);
		this.aiEnabled = aiEnabled;
		this.aiServiceOption = Util.fixNull(aiServiceOption);
		this.aiModel = Util.fixNull(aiModel);
	}

	public String getCtPath() { return ctPath; }
	public String getTeamAddress() { return teamAddress; }
	public String getTeamPort() { return teamPort; }
	public String getLicenseOption() { return licenseOption; }
	public String getServerIp() { return serverIp; }
	public String getPort() { return port; }
	public boolean isAiEnabled() { return aiEnabled; }
	public String getAiServiceOption() { return aiServiceOption; }
	public String getAiModel() { return aiModel; }

	@Override
	public void setUp(Context context, Run<?, ?> build, FilePath workspace, Launcher launcher, TaskListener listener,
			EnvVars initialEnvironment) throws IOException, InterruptedException {
		BaseWorkPath baseWorkPath = new BaseWorkPath(workspace);
		baseWorkPath.initWorkspace();

		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		String buildCtPath = StringUtils.defaultIfBlank(ctPath, globalDescriptor.getGlobalCtPath());
		String buildTeamAddress = StringUtils.defaultIfBlank(teamAddress, globalDescriptor.getGlobalTeamAddress());
		String buildTeamPort = StringUtils.defaultIfBlank(teamPort, globalDescriptor.getGlobalTeamPort());

		context.env(Const.CTPATH, buildCtPath);
		context.env(Const.TEAM_ADDRESS, buildTeamAddress);
		context.env(Const.TEAM_PORT, buildTeamPort);

		initialEnvironment.put(Const.CTPATH, buildCtPath);
		initialEnvironment.put(Const.AI_SERVER_REGISTERED, Boolean.FALSE.toString());
		CTCommandExecutor commandExecutor = new CTCommandExecutor(build, workspace, initialEnvironment, launcher, listener);
		boolean aiServerRegistered = false;

		switch (StringUtils.defaultIfBlank(licenseOption,
				StringUtils.defaultIfBlank(globalDescriptor.getGlobalLicenseOption(), "NODELOCKED"))) {
		case "FLOATING": {
			commandExecutor.execute(new LicenseRegisterCommand(workspace,
					StringUtils.defaultIfBlank(serverIp, globalDescriptor.getGlobalServerIp()),
					StringUtils.defaultIfBlank(port, globalDescriptor.getGlobalPort())));
			break;
		}
		case "NODELOCKED": {
			File ctLicPath = new File(buildCtPath, Const.CT_LIC_PATH);
			if (!ctLicPath.exists()) {
				throw new IOException(
						"License file should be copied to CT installation path: " + ctLicPath.getAbsolutePath());
			}
			commandExecutor.execute(new LicenseRegisterCommand(workspace));
			break;
		}
		}

		AIServerConfiguration aiServerConfiguration = AIServerConfiguration.resolve(this, globalDescriptor);
		if (aiServerConfiguration.isEnabled()) {
			String validationMessage = aiServerConfiguration.getValidationMessage();
			if (validationMessage == null) {
				Path modelsPath = globalDescriptor.findModelsPath(buildCtPath);
				if (modelsPath == null || !modelsPath.toFile().exists()) {
					listener.getLogger().println(Messages.CTBuildWrapper_ModelListUnavailable());
				} else {
					new FilePath(baseWorkPath.getAiGlobalDataPath(), Const.MODELS)
							.copyFrom(new FilePath(modelsPath.toFile()));
					if (aiServerConfiguration.getService() == AIService.ALIRA) {
						commandExecutor.execute(new AIServerRegisterCommand(workspace, aiServerConfiguration.getIp(),
								aiServerConfiguration.getPort()));
					} else {
						commandExecutor.execute(new AIServerRegisterCommand(workspace, aiServerConfiguration.getService(),
								aiServerConfiguration.getModel(), aiServerConfiguration.getApiKey()));
					}
					aiServerRegistered = true;
				}
			} else {
				listener.getLogger().println(validationMessage);
			}
		}
		context.env(Const.AI_SERVER_REGISTERED, Boolean.toString(aiServerRegistered));
		initialEnvironment.put(Const.AI_SERVER_REGISTERED, Boolean.toString(aiServerRegistered));
	}

	@Symbol("ctEnvironment")
	@Extension
	public static final class DescriptorImpl extends BuildWrapperDescriptor {
		private static final List<AIService> DEFAULT_AI_SERVICE_ORDER = Collections.unmodifiableList(Arrays.asList(
				AIService.ALIRA,
				AIService.OPENAI,
				AIService.ANTHROPIC,
				AIService.GOOGLE));

		private String globalCtPath;
		private String globalTeamAddress;
		private String globalTeamPort;
		private String globalLicenseOption;
		private String globalServerIp;
		private String globalPort;
		private List<AIServerGlobalConfiguration> globalAiServerConfigurations = new ArrayList<>();

		public DescriptorImpl() {
			load();
			if (globalAiServerConfigurations == null) {
				globalAiServerConfigurations = new ArrayList<>();
			}
		}

		public void setGlobal(String globalCtPath, String globalTeamAddress, String globalTeamPort,
				String globalLicenseOption, String globalServerIp, String globalPort) {
			this.globalCtPath = globalCtPath;
			this.globalTeamAddress = globalTeamAddress;
			this.globalTeamPort = globalTeamPort;
			this.globalLicenseOption = globalLicenseOption;
			this.globalServerIp = globalServerIp;
			this.globalPort = globalPort;
			save();
		}

		public String getGlobalCtPath() { return globalCtPath; }
		public String getGlobalTeamAddress() { return globalTeamAddress; }
		public String getGlobalTeamPort() { return globalTeamPort; }
		public String getGlobalLicenseOption() { return globalLicenseOption; }
		public String getGlobalServerIp() { return globalServerIp; }
		public String getGlobalPort() { return globalPort; }

		public List<AIServerGlobalConfiguration> getGlobalAiServerConfigurations() {
			if (globalAiServerConfigurations == null) {
				globalAiServerConfigurations = new ArrayList<>();
			}
			return globalAiServerConfigurations;
		}

		public void setGlobalAiServerConfigurations(List<AIServerGlobalConfiguration> globalAiServerConfigurations) {
			this.globalAiServerConfigurations = globalAiServerConfigurations == null
					? new ArrayList<>()
					: new ArrayList<>(globalAiServerConfigurations);
		}

		public List<Descriptor<AIServerGlobalConfiguration>> getGlobalAiServerConfigurationsDescriptors() {
			return Jenkins.get().getDescriptorList(AIServerGlobalConfiguration.class).stream()
					.filter(AIServerGlobalConfigurationDescriptor.class::isInstance)
					.map(AIServerGlobalConfigurationDescriptor.class::cast)
					.sorted(Comparator.comparingInt(descriptor -> getAiServiceOrder(descriptor.getService())))
					.map(descriptor -> (Descriptor<AIServerGlobalConfiguration>) descriptor)
					.collect(Collectors.toList());
		}

		@Override
		public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
			globalAiServerConfigurations = new ArrayList<>();
			req.bindJSON(this, json);
			globalCtPath = json.getString("globalCtPath");
			globalTeamAddress = json.has("globalTeamAddress") ? json.getString("globalTeamAddress") : null;
			globalTeamPort = json.has("globalTeamPort") ? json.getString("globalTeamPort") : null;
			globalServerIp = json.has("globalServerIp") ? json.getString("globalServerIp") : null;
			globalPort = json.has("globalPort") ? json.getString("globalPort") : null;
			globalLicenseOption = json.has("globalLicenseOption") ? json.getString("globalLicenseOption") : "NODELOCKED";
			save();
			return super.configure(req, json);
		}

		public ListBoxModel doFillAiServiceOptionItems() {
			ListBoxModel items = new ListBoxModel();
			for (AIService service : getConfiguredAiServices()) {
				items.add(service.getServiceName(), service.name());
			}
			return items;
		}

		private List<AIService> getConfiguredAiServices() {
			List<AIService> services = getGlobalAiServerConfigurations().stream()
					.map(AIServerGlobalConfiguration::getService)
					.distinct()
					.sorted(Comparator.comparingInt(DescriptorImpl::getAiServiceOrder))
					.collect(Collectors.toList());
			return services.isEmpty() ? getDefaultAiServiceOrder() : services;
		}

		Optional<AIServerGlobalConfiguration> findGlobalAiServerConfiguration(AIService service) {
			return getGlobalAiServerConfigurations().stream()
					.filter(configuration -> configuration.getService() == service)
					.findFirst();
		}

		private static List<AIService> getDefaultAiServiceOrder() {
			return DEFAULT_AI_SERVICE_ORDER;
		}

		private static int getAiServiceOrder(AIService service) {
			List<AIService> order = getDefaultAiServiceOrder();
			int index = order.indexOf(service);
			return index < 0 ? order.size() : index;
		}

		public ListBoxModel doFillAiModelSelectItems(@QueryParameter String ctPath, @QueryParameter boolean aiEnabled,
				@QueryParameter String aiServiceOption) {
			ListBoxModel items = new ListBoxModel();
			if (!aiEnabled) {
				items.add(StringUtils.EMPTY, StringUtils.EMPTY);
				return items;
			}

			if (StringUtils.isBlank(aiServiceOption)) {
				items.add(StringUtils.EMPTY, StringUtils.EMPTY);
				return items;
			}

			AIService aiService;
			try {
				aiService = AIService.valueOf(aiServiceOption);
			} catch (IllegalArgumentException e) {
				items.add(Messages.CTBuildWrapper_ModelListUnavailable(), StringUtils.EMPTY);
				return items;
			}

			if (aiService == AIService.ALIRA) {
				items.add(AIService.ALIRA.getServiceName(), AIService.ALIRA.name());
				return items;
			}

			String effectiveCtPath = StringUtils.defaultIfBlank(ctPath, globalCtPath);
			if (StringUtils.isBlank(effectiveCtPath)) {
				items.add(StringUtils.EMPTY, StringUtils.EMPTY);
				return items;
			}

			try {
				Path modelsPath = findModelsPath(effectiveCtPath);
				if (modelsPath == null || !modelsPath.toFile().exists()) {
					items.add(Messages.CTBuildWrapper_ModelListUnavailable(), StringUtils.EMPTY);
					return items;
				}

				Map<AIService, List<String>> serviceModelMap = AIUtil.parse(modelsPath);
				List<String> models = serviceModelMap == null ? null : serviceModelMap.get(aiService);
				if (models == null || models.isEmpty()) {
					items.add(Messages.CTBuildWrapper_ModelListUnavailable(), StringUtils.EMPTY);
					return items;
				}

				for (String model : models) {
					items.add(model);
				}
			} catch (IllegalArgumentException | IOException e) {
				items.add(Messages.CTBuildWrapper_ModelListUnavailable(), StringUtils.EMPTY);
			}
			return items;
		}

		private Path findModelsPath(String ctPath) throws IOException {
			if (StringUtils.isBlank(ctPath)) {
				return null;
			}

			Path globalModelsPath = findGlobalModelsPath(ctPath);
			if (globalModelsPath != null && globalModelsPath.toFile().exists()) {
				return globalModelsPath;
			}

			Path pluginsDir = Paths.get(ctPath, "plugins");
			if (!pluginsDir.toFile().exists()) {
				return null;
			}

			try (DirectoryStream<Path> stream = Files.newDirectoryStream(pluginsDir, "com.codescroll.ai_*")) {
				for (Path aiPluginDir : stream) {
					return aiPluginDir.resolve("config").resolve("models");
				}
			}

			return null;
		}

		private Path findGlobalModelsPath(String ctPath) {
			try {
				return Const.getCtGlobalAiModelsPath(ctPath);
			} catch (RuntimeException e) {
				return null;
			}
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
