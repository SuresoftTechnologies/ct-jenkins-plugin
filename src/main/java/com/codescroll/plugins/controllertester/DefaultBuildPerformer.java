package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.codescroll.plugins.controllertester.buildoption.IBuildOption;
import com.codescroll.plugins.controllertester.buildoption.ProjectSettingOption;
import com.codescroll.plugins.controllertester.buildoption.ReportOption;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.model.MappingFile;
import com.codescroll.plugins.controllertester.util.CTLogger;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.model.Run;
import hudson.model.TaskListener;

public class DefaultBuildPerformer {

	private final List<IBuildOption> buildOptions;
	private final Map<Class<? extends IBuildOption>, IBuildOption> buildOptionsMap = new HashMap<>();
	private final CTLogger logger;

	public DefaultBuildPerformer(List<IBuildOption> buildOptions, TaskListener listener) {
		this.buildOptions = buildOptions;
		for(IBuildOption option : buildOptions){
			buildOptionsMap.put(option.getClass(), option);
		}
		this.logger = new CTLogger(listener.getLogger());
	}

	public void performCommandExecution(Run<?, ?> run, CTCommandExecutor commandExecutor, BaseWorkPath baseWorkpath)
			throws IOException, InterruptedException {
		ProjectSettingOption projectSettingOption = (ProjectSettingOption) buildOptionsMap.get(ProjectSettingOption.class);
		ReportOption reportOption = (ReportOption) buildOptionsMap.get(ReportOption.class);
		
		// 사용자가 입력한 mapping file 경로가 있을 경우 임시로 복사해둔 mapping file 경로를 사용
		MappingFile resolvedMappingFile = new MappingFile(commandExecutor.getWorkspace(),
				projectSettingOption.getLocalProjectMappingFilePath());
		
		CTProject ctProject;
		if (projectSettingOption.isGeneralProject()) {
			ctProject = CTProject.create(commandExecutor.getWorkspace(), projectSettingOption.getLocalProjectPath(),
					resolvedMappingFile);
		} else {
			ctProject = CTProject.create(commandExecutor.getWorkspace(), projectSettingOption.getProjectName(),
					commandExecutor.getEnv().get(Const.TEAM_ADDRESS), commandExecutor.getEnv().get(Const.TEAM_PORT));
		}
		
		projectSettingOption.setProjectName(ctProject.getProjectName());
		logger.logBuildSummary(buildOptionsMap);

		// set ini
		configureIni(commandExecutor.getEnv(), ctProject.getProjectName(), baseWorkpath.getReportPath(), reportOption);

		// import project
		commandExecutor.execute(ctProject.getImportProjectCommand());

		for (IBuildOption buildOption : buildOptions) {
			if (buildOption.isEnabled()) {
				buildOption.perform(commandExecutor, ctProject, buildOptionsMap);
			}
		}
	}

	private void configureIni(EnvVars env, String projectName, FilePath reportPath, ReportOption reportOption) {
		env.put(Const.NAME, projectName);

		String replacedReportPath = reportPath.getRemote().replace(Const.REV_SEPARATOR, Const.SEPARATOR);
		env.put(Const.OUTPUT_DIR, replacedReportPath);
		env.put(Const.HTML, String.valueOf(reportOption.isHtmlReport()));
		env.put(Const.PDF, String.valueOf(reportOption.isPdfReport()));
	}

}
