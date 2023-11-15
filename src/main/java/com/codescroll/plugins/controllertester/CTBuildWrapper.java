package com.codescroll.plugins.controllertester;

import java.io.IOException;

import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.StaplerRequest;

import com.codescroll.plugins.controllertester.model.License;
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
	
	private String serverOs;
	private String serverIp;
	private String port;
	
	@DataBoundConstructor
	public CTBuildWrapper(String ctPath, String teamAddress, String teamPort, String licenseOption,
			String serverOs, String serverIp, String port) {
		this.ctPath = ctPath;
		this.teamAddress = Util.fixNull(teamAddress);
		this.teamPort = Util.fixNull(teamPort);
		this.licenseOption = licenseOption;
		this.serverOs = Util.fixNull(serverOs);
		this.serverIp = Util.fixNull(serverIp);
		this.port = Util.fixNull(port);

		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();

		globalDescriptor.setGlobal(ctPath, teamAddress, teamPort, licenseOption, serverOs, serverIp, port);
	}
	
	public String getCtPath() { return ctPath; }
	public String getTeamAddress() { return teamAddress; }
	public String getTeamPort() { return teamPort; }
	public String getLicenseOption() { return licenseOption; }
	public String getServerOs() { return serverOs; }
	public String getServerIp() { return serverIp; }
	public String getPort() { return port; }

	@Override
	public void setUp(Context context, Run<?, ?> build, FilePath workspace, Launcher launcher, TaskListener listener,
			EnvVars initialEnvironment) throws IOException, InterruptedException {
		
		DescriptorImpl globalDescriptor = (DescriptorImpl) getDescriptor();
		
		context.env(Const.CTPATH, globalDescriptor.getGlobalCtPath());
		
		context.env(Const.TEAM_ADDRESS, globalDescriptor.getGlobalTeamAddress());
		context.env(Const.TEAM_PORT, globalDescriptor.getGlobalTeamPort());
		
		context.env(Const.SERVER_OS, globalDescriptor.getGlobalServerOs());
		context.env(Const.SERVER_IP, globalDescriptor.getGlobalServerIp());
		context.env(Const.PORT, globalDescriptor.getGlobalPort());
		context.env(Const.LICENSE_TYPE, License.getLicenseOption(globalDescriptor.getGlobalLicenseOption()));
		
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
		private String globalServerOs;
		private String globalServerIp;
		private String globalPort;

		public DescriptorImpl() {
			load();
		}

		public void setGlobal(String globalCtPath, String globalTeamAddress, String globalTeamPort,
				String globalLicenseOption, String globalServerOs, String globalServerIp, String globalPort) {
			this.globalCtPath = globalCtPath;
			this.globalTeamAddress = globalTeamAddress;
			this.globalTeamPort = globalTeamPort;
			this.globalLicenseOption = globalLicenseOption;
			this.globalServerOs = globalServerOs;
			this.globalServerIp = globalServerIp;
			this.globalPort = globalPort;
			save();
		}

		public String getGlobalCtPath() { return globalCtPath; }
		public String getGlobalTeamAddress() { return globalTeamAddress; }
		public String getGlobalTeamPort() { return globalTeamPort; }
		public String getGlobalLicenseOption() { return globalLicenseOption; }
		public String getGlobalServerOs() { return globalServerOs; }
		public String getGlobalServerIp() { return globalServerIp; }		
		public String getGlobalPort() { return globalPort; }

		@Override
		public boolean configure(StaplerRequest req, JSONObject json) throws FormException {
			globalCtPath = json.getString("globalCtPath");
			globalTeamAddress = json.getString("globalTeamAddress");
			globalTeamPort = json.getString("globalTeamPort");
			globalServerIp = json.getString("globalServerIp");
			globalServerOs = json.getString("globalServerOs");
			globalPort = json.getString("globalPort");
			globalLicenseOption= json.getString("globalLicenseOption");
			save();
			return super.configure(req, json);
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
