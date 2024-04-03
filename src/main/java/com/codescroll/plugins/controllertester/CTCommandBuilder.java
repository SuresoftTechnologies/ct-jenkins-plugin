package com.codescroll.plugins.controllertester;

import java.io.IOException;

import org.kohsuke.stapler.DataBoundConstructor;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.EnvVars;
import hudson.Extension;
import hudson.FilePath;
import hudson.Launcher;
import hudson.model.AbstractBuild;
import hudson.model.AbstractProject;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.tasks.BatchFile;
import hudson.tasks.BuildStepDescriptor;
import hudson.tasks.Builder;
import hudson.tasks.CommandInterpreter;
import hudson.tasks.Shell;
import jenkins.tasks.SimpleBuildStep;

public class CTCommandBuilder extends Builder implements SimpleBuildStep {
	// Project from Local
	private String command;
	
	@DataBoundConstructor
	public CTCommandBuilder(String command) {
		this.command = command;
	}
	
	public String getCommand() {
		return command;
	}
	
	@Override
	public void perform(Run<?, ?> run, FilePath workspace, EnvVars env, Launcher launcher, TaskListener listener)
			throws InterruptedException, IOException {
		
		CommandInterpreter commandInterpreter;
		if (launcher.isUnix()) {
			String binShCommand = String.join(Const.EMPTY, Const.SHELL_PREFIX, Const.CMD_BIN_SH);
			String cdCtPathCommand = String.join(Const.BLANK, Const.CMD_CD, env.get(Const.CTPATH));
			String finalCommand = String.join(Const.NEXT_LINE, binShCommand, cdCtPathCommand, command);
			commandInterpreter = new Shell(finalCommand);
		} else {			
			String cdCtPathCommand = String.join(Const.BLANK, Const.CMD_CD, Const.CMD_WIN_D, env.get(Const.CTPATH));
			String finalCommand = String.join(Const.NEXT_LINE, cdCtPathCommand, command);
			commandInterpreter = new BatchFile(finalCommand);
		}
		
		if (!commandInterpreter.perform((AbstractBuild<?, ?>)run, launcher, listener)) {
			run.setResult(Result.FAILURE);
		}
	}
	
	@Extension
	public static final class DescriptorImpl extends BuildStepDescriptor<Builder> {
		
		public DescriptorImpl() {
			load();
		}
		
		@Override
		public String getDisplayName() {
			return "CT (Controller Tester) custom command";
		}

		@Override
		public boolean isApplicable(@SuppressWarnings("rawtypes") Class<? extends AbstractProject> jobType) {
			return true;
		}
	}
}
