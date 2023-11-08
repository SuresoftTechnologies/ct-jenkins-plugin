package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.util.List;

import org.jenkinsci.lib.dtkit.type.TestType;
import org.jenkinsci.plugins.xunit.XUnitPublisher;
import org.jenkinsci.plugins.xunit.types.XUnitDotNetTestType;
import org.kohsuke.stapler.AncestorInPath;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.interceptor.RequirePOST;

import com.codescroll.plugins.controllertester.coverage.ct.CTPublisher;
import com.codescroll.plugins.controllertester.model.GitInfo;
import com.codescroll.plugins.controllertester.model.IniExecutionCommand;
import com.codescroll.plugins.controllertester.model.SelfHealingCommand;
import com.codescroll.plugins.controllertester.model.SyncSourceCommand;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.GitRepositoryUtil;
import com.codescroll.plugins.controllertester.util.PathFinder;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;
import com.google.inject.Inject;

import hudson.EnvVars;
import hudson.Extension;
import hudson.FilePath;
import hudson.Launcher;
import hudson.Util;
import hudson.model.AbstractBuild;
import hudson.model.AbstractProject;
import hudson.model.Item;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.plugins.git.UserRemoteConfig;
import hudson.tasks.ArtifactArchiver;
import hudson.tasks.BuildStepDescriptor;
import hudson.tasks.Builder;
import hudson.util.FormValidation;
import hudson.util.ListBoxModel;
import jenkins.tasks.SimpleBuildStep;

public class CTDefaultBuilder extends Builder implements SimpleBuildStep {
	
	private static final String GENERAL_PROJECT = "generalProject";
	private static final String ARTIFACT_PATTERN = "ct/report/TestReport_*.*, self-healing/**";
	private static final String TESTRESULT_PATTERN = "ct/report/Jenkins/TestResult.xml";
	
	private static final String COVERAGE_PATTERN = "ct/report/Jenkins/CoverageResult.xml";
	private static final int THRESHOLD_MODE = 0;
	private static final String TEST_TIME_MARGIN = "3000";
	
	/**
	 * Repository Option
	 */
	private String projectOption;
	
	/**
	 * Project from Local
	 */
	private String localProjectPath;
	
	/**
	 * Project from team
	 */
	private String projectName;
	
	/**
	 * Source Code from Git
	 */
	private boolean sourceCodeOption;
	private String gitSourcePath;
	private String gitSourceRootPath;
	private String gitSourceBranch;
	private String credentialsId;
	
	// Test Execution
	private boolean isRtvTest;
	private boolean selfHealing;
	private boolean autoCommit;
	private String retryCount;
	
	// Report Format
	private boolean htmlReport;
	private boolean pdfReport;
	
	@DataBoundConstructor
	public CTDefaultBuilder(String projectOption, String localProjectPath, String projectName, boolean sourceCodeOption,
			String gitSourcePath, String gitSourceRootPath, String gitSourceBranch, String credentialsId,
			boolean isRtvTest, boolean selfHealing, boolean autoCommit, String retryCount, boolean htmlReport,
			boolean pdfReport) {
		this.projectOption = projectOption;
		this.localProjectPath = localProjectPath;
		this.projectName = projectName;
		this.sourceCodeOption = sourceCodeOption;
		this.gitSourcePath = gitSourcePath;
		this.gitSourceRootPath = Util.fixNull(gitSourceRootPath);
		this.gitSourceBranch = gitSourceBranch;
		this.credentialsId = credentialsId;
		this.isRtvTest = isRtvTest;
		this.selfHealing = selfHealing;
		this.autoCommit = autoCommit;
		this.retryCount = retryCount;
		this.htmlReport = htmlReport;
		this.pdfReport = pdfReport;
	}
	
	public String getProjectOption() { return projectOption; }
	public String getLocalProjectPath() { return localProjectPath; }
	public String getProjectName() { return projectName; }
	public boolean getSourceCodeOption() { return sourceCodeOption; }
	public String getGitSourcePath() { return gitSourcePath; }
	public String getGitSourceBranch() { return gitSourceBranch; }
	public String getGitSourceRootPath() { return gitSourceRootPath; }
	public String getCredentialsId() { return credentialsId; }
	public boolean getRtvTest() { return isRtvTest; }
	public boolean getSelfHealing() { return selfHealing; }
	public boolean getAutoCommit() { return autoCommit; }
	public String getRetryCount() { return retryCount; }
	public boolean getHtmlReport() { return htmlReport; }
	public boolean getPdfReport() { return pdfReport; }
	
	@Override
	public void perform(Run<?, ?> run, FilePath workspace, EnvVars env, Launcher launcher, TaskListener listener)
			throws InterruptedException, IOException {
		PathProvider pathProvider = new PathProvider(workspace);
		
		CTCommandExecutor commandExecutor = new CTCommandExecutor(env, launcher, listener);
		
		initWorkspace(pathProvider);
		
		ResourceFileUtil.writeLicenseInfo(pathProvider, env);
		
		// typecast Run to AbstractBuild -> make possible to add publishers to a project
		AbstractBuild<?, ?> build = (AbstractBuild<?, ?>) run;
		addArtifact(build.getProject());
		
		CTProject ctProject = isGeneralProject(projectOption) ?
				 CTProject.create(pathProvider, localProjectPath) : CTProject.create(pathProvider, projectName, env.get(Const.TEAM_ADDRESS), env.get(Const.TEAM_PORT));

		// set ini
		configureIni(env, ctProject.getProjectName(), pathProvider.getReportPath());
		
		// import project
		commandExecutor.execute(ctProject.getImportProjectCommand());
		
		if (sourceCodeOption) {
			// clone sources from Git
			listener.getLogger().println("Update Source Code from SCM");
			GitInfo gitInfo = new GitInfo(gitSourcePath, gitSourceRootPath, gitSourceBranch, credentialsId);
			GitRepositoryUtil.cloneSources(gitInfo, pathProvider.getTempSourcesPath(), run, env, listener);
			
			// compare project sources with new sources to get deleted files
			List<FilePath> importedSourceFiles = ctProject.getImportedSourceFiles();
			List<FilePath> clonedSourceFiles = PathFinder.findSourceFilesIn(pathProvider.getTempSourcesPath());
			List<String> deletedList = GitRepositoryUtil.getFilesOnlyInOriginals(importedSourceFiles, clonedSourceFiles);
			
			// update project sources to new sources
			FilePath cloneGitSourcePath = new FilePath(pathProvider.getTempSourcesPath(), gitSourceRootPath);
			GitRepositoryUtil.updateSourceCode(importedSourceFiles, cloneGitSourcePath);
			
			// compare project sources with new sources to get added files
			List<FilePath> sourceFilesAfterReplace = ctProject.getImportedSourceFiles();
			List<String> addedList = GitRepositoryUtil.getFilesOnlyInOriginals(sourceFilesAfterReplace, importedSourceFiles);
			
			if (!addedList.isEmpty() || !deletedList.isEmpty()) {
				commandExecutor.execute(new SyncSourceCommand(pathProvider, ctProject.getProjectName(), addedList, deletedList));
			}
		}
		
		// execute
		commandExecutor.execute(new IniExecutionCommand(pathProvider, env, ctProject.getProjectName(), true, true));
		
		// self-healing
		if (selfHealing) {
			commandExecutor.execute(new SelfHealingCommand(pathProvider, ctProject.getProjectName(), retryCount, autoCommit, env.get(Const.TEST_ENV_KIND)));

			if (pathProvider.getSelfHealedProjectPath(ctProject.getProjectName()).exists()) {
				commandExecutor.execute(new IniExecutionCommand(pathProvider, env, pathProvider.getSelfHealedProjectName(ctProject.getProjectName()), false, false));
			}
		}
	}
	
	private void initWorkspace(PathProvider pathProvider) {
		try {
			// delete workspace
			pathProvider.getWorkspace().deleteRecursive();
			
			// create license path
			pathProvider.getFloatingLicensePath().mkdirs();
			
			// create ini, report, project, source, workspace path
			pathProvider.getIniPath().mkdirs();
			pathProvider.getReportPath().mkdirs();
			pathProvider.getTempProjectPath().mkdirs();
			pathProvider.getTempSourcesPath().mkdirs();
			pathProvider.getCtWorkspacePath().mkdirs();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
	}

	private boolean isGeneralProject(String projectOption) {
		return projectOption.equals(GENERAL_PROJECT);
	}

	private void configureIni(EnvVars env, String projectName, FilePath reportPath) {
		env.put(Const.NAME, projectName);
		env.put(Const.REMOTE_TARGET, String.valueOf(isRtvTest));

		String replacedReportPath = reportPath.getRemote().replace(Const.REV_SEPARATOR, Const.SEPARATOR);
		env.put(Const.OUTPUT_DIR, replacedReportPath);
		env.put(Const.TEST_ENV_KIND, isRtvTest ? Const.TEST_ENV_KIND_RTV_OR_TARGET : Const.TEST_ENV_KIND_HOST);
		env.put(Const.HTML, String.valueOf(htmlReport));
		env.put(Const.PDF, String.valueOf(pdfReport));
	}
	
	// artifacts
	private void addArtifact(AbstractProject<?, ?> project) {
		
		// ArtifactArchiver
		if (project.getPublishersList().get(ArtifactArchiver.class) == null) {
			ArtifactArchiver artifactArchiver = new ArtifactArchiver(ARTIFACT_PATTERN);
			artifactArchiver.setOnlyIfSuccessful(true);
			project.getPublishersList().add(artifactArchiver);
		}
		
		// ct coverage
		if (project.getPublishersList().get(CTPublisher.class) == null) {
			CTPublisher ctPublisher = new CTPublisher();
			ctPublisher.setExecPattern(COVERAGE_PATTERN);
			project.getPublishersList().add(ctPublisher);
		}
		
		// Xunit Result
		if (project.getPublishersList().get(XUnitPublisher.class) == null) {
			TestType[] testType = { new XUnitDotNetTestType(TESTRESULT_PATTERN) };
			XUnitPublisher xunitPublisher = new XUnitPublisher(testType, /* thresholds */null, THRESHOLD_MODE, TEST_TIME_MARGIN);
			project.getPublishersList().add(xunitPublisher);
		}
	}
	
	@Extension
	public static final class DescriptorImpl extends BuildStepDescriptor<Builder> {
		
		@Inject
		private UserRemoteConfig.DescriptorImpl delegate;
		
		public DescriptorImpl() {
			load();
		}
		
		public ListBoxModel doFillCredentialsIdItems(@AncestorInPath Item project,
				@QueryParameter String gitSourcePath,
				@QueryParameter String credentialsId) {
			return delegate.doFillCredentialsIdItems(project, gitSourcePath, credentialsId);
		}

		@RequirePOST
		public FormValidation doCheckLocalProjectPath(@QueryParameter String localProjectPath) {
			if (localProjectPath.isEmpty()) {
            	return FormValidation.error(Messages.CTDefaultBuilder_DescriptorImpl_errors_missingLocalProjectPath());
            }
            return FormValidation.ok();
        }
		
		@RequirePOST
		public FormValidation doCheckGitSourceBranch(@QueryParameter String gitSourceBranch) {
			if (gitSourceBranch.isEmpty()) {
            	return FormValidation.error(Messages.CTDefaultBuilder_DescriptorImpl_errors_missingGitProjectBranch());
            }
            return FormValidation.ok();
        }
		
		@RequirePOST
		public FormValidation doCheckCredentialsId(@AncestorInPath Item item,
										@QueryParameter String gitSourcePath,
									    @QueryParameter String credentialsId) {
			return delegate.doCheckCredentialsId(item, gitSourcePath, credentialsId);
		}
		
		@Override
		public String getDisplayName() {
			return Messages.CTDefaultBuilder_DisplayName();
		}

		@Override
		public boolean isApplicable(Class<? extends AbstractProject> jobType) {
			return true;
		}
	}
}
