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
	// node-locked
	private String licenseFilePath;
	
	// floating
	private String serverIp;
	private String port;
	
	// AI
	private String aiServiceOption;
	private String aliraIp;
	private String aliraPort;
	private String openAiModel;
	private String openAiKey;
	
	@DataBoundConstructor
	public CTBuildWrapper(String ctPath, String teamAddress, String teamPort, String licenseOption,
			String licenseFilePath, String serverIp, String port, String aiServiceOption, String aliraIp,
			String aliraPort, String openAiModel, String openAiKey) {
		this.ctPath = ctPath;
		this.teamAddress = Util.fixNull(teamAddress);
		this.teamPort = Util.fixNull(teamPort);
		this.licenseOption = Util.fixNull(licenseOption);
		this.licenseFilePath = Util.fixNull(licenseFilePath);
		this.serverIp = Util.fixNull(serverIp);
		this.port = Util.fixNull(port);
		this.aiServiceOption = Util.fixNull(aiServiceOption);
		this.aliraIp = Util.fixNull(aliraIp);
		this.aliraPort = Util.fixNull(aliraPort);
		this.openAiModel = Util.fixNull(openAiModel);
		this.openAiKey = Util.fixNull(openAiKey);

		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		globalDescriptor.setGlobal(ctPath, teamAddress, teamPort, licenseOption, licenseFilePath, serverIp, port,
				aiServiceOption, aliraIp, aliraPort, openAiModel, openAiKey);
	}

	public String getCtPath() { return ctPath; }
	public String getTeamAddress() { return teamAddress; }
	public String getTeamPort() { return teamPort; }
	public String getLicenseOption() { return licenseOption; }
	public String getLicenseFilePath() { return licenseFilePath; }
	public String getServerIp() { return serverIp; }
	public String getPort() { return port; }
	public String getAiServiceOption() { return aiServiceOption; }
	public String getAliraIp() { return aliraIp; }
	public String getAliraPort() { return aliraPort; }
	public String getOpenAiModel() { return openAiModel; }
	public String getOpenAiKey() { return openAiKey; }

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
			commandExecutor.execute(
					new LicenseRegisterCommand(workspace, new File(globalDescriptor.getGlobalLicenseFilePath())));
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
				commandExecutor.execute(new AIServerRegisterCommand(workspace, AIService.OPENAI,
						globalDescriptor.getGlobalOpenAiModel(), globalDescriptor.getGlobalOpenAiKey()));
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
		private String globalLicenseFilePath;
		private String globalServerIp;
		private String globalPort;
		
		// AI
		private String globalAiServiceOption;
		private String globalAliraIp;
		private String globalAliraPort;
		private String globalOpenAiModel;
		private String globalOpenAiKey;

		public DescriptorImpl() {
			load();
		}

		public void setGlobal(String globalCtPath, String globalTeamAddress, String globalTeamPort,
				String globalLicenseOption, String globalLicenseFilePath, String globalServerIp, String globalPort,
				String globalAiServiceOption, String globalAliraIp, String globalAliraPort, String globalOpenAiModel,
				String globalOpenAiKey) {
			this.globalCtPath = globalCtPath;
			this.globalTeamAddress = globalTeamAddress;
			this.globalTeamPort = globalTeamPort;
			this.globalLicenseOption = globalLicenseOption;
			this.globalLicenseFilePath = globalLicenseFilePath;
			this.globalServerIp = globalServerIp;
			this.globalPort = globalPort;
			this.globalAiServiceOption = globalAiServiceOption;
			this.globalAliraIp = globalAliraIp;
			this.globalAliraPort = globalAliraPort;
			this.globalOpenAiModel = globalOpenAiModel;
			this.globalOpenAiKey = globalOpenAiKey;
			save();
		}

		public String getGlobalCtPath() { return globalCtPath; }
		public String getGlobalTeamAddress() { return globalTeamAddress; }
		public String getGlobalTeamPort() { return globalTeamPort; }
		public String getGlobalLicenseOption() { return globalLicenseOption; }
		public String getGlobalLicenseFilePath() { return globalLicenseFilePath; }
		public String getGlobalServerIp() { return globalServerIp; }		
		public String getGlobalPort() { return globalPort; }
		public String getGlobalAiServiceOption() { return globalAiServiceOption; }
		public String getGlobalAliraIp() { return globalAliraIp; }
		public String getGlobalAliraPort() { return globalAliraPort; }
		public String getGlobalOpenAiModel() { return globalOpenAiModel; }
		public String getGlobalOpenAiKey() { return globalOpenAiKey; }

		@Override
		public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
			globalCtPath = json.getString("globalCtPath");
			globalTeamAddress = json.has("globalTeamAddress") ? json.getString("globalTeamAddress") : null;
			globalTeamPort = json.has("globalTeamPort") ? json.getString("globalTeamPort") : null;
			globalLicenseFilePath = json.has("globalLicenseFilePath") ? json.getString("globalLicenseFilePath") : null;
			globalServerIp = json.has("globalServerIp") ? json.getString("globalServerIp") : null;
			globalPort = json.has("globalPort") ? json.getString("globalPort") : null;
			globalLicenseOption= json.has("globalLicenseOption") ? json.getString("globalLicenseOption") : "NODELOCKED";
			globalAiServiceOption = json.has("globalAiServiceOption") ? json.getString("globalAiServiceOption") : "ALIRA";
			globalAliraIp = json.has("globalAliraIp") ? json.getString("globalAliraIp") : null;
			globalAliraPort = json.has("globalAliraPort") ? json.getString("globalAliraPort") : null;
			globalOpenAiModel = json.has("globalOpenAiModel") ? json.getString("globalOpenAiModel") : null;
			globalOpenAiKey = json.has("globalOpenAiKey") ? json.getString("globalOpenAiKey") : null;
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
			ListBoxModel items = new ListBoxModel();
			for (String model : AIService.OPENAI.getModels()) {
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
