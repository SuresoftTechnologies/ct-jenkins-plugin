package com.codescroll.plugins.controllertester;

import java.io.IOException;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.Launcher;
import hudson.Launcher.ProcStarter;
import hudson.model.Result;
import hudson.model.TaskListener;

public class CTCommandExecutor {
	
	private EnvVars env;
	private TaskListener listener;
	private Launcher launcher;
	private ProcStarter cmdProcStarter;
	
	public CTCommandExecutor(EnvVars env, Launcher launcher, TaskListener listener) {
		this.env = env;
		this.listener = listener;
		this.launcher = launcher;
		this.cmdProcStarter = launcher.launch().stdout(listener).stderr(listener.getLogger());
	}
	
	public void execute(Command command) {
		FilePath ctPath = new FilePath(launcher.getChannel(), env.get(Const.CTPATH));
		try {
			int result = cmdProcStarter.pwd(ctPath)
					.envs(env)
					.cmds(command.getCommand(launcher.isUnix()))
					.join();
			
			if (result != Result.SUCCESS.ordinal) {
				listener.getLogger().println(command.getErrorMessage());
			}
		} catch (IOException e) {
			listener.getLogger().println(command.getErrorMessage());
		} catch (InterruptedException e) {
			listener.getLogger().println(command.getErrorMessage());
			Thread.currentThread().interrupt();
		}
	}
}
