package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.jenkinsci.Symbol;
import org.jenkinsci.plugins.gitclient.GitClient;
import org.jenkinsci.plugins.gitclient.GitURIRequirementsBuilder;
import org.kohsuke.stapler.AncestorInPath;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.interceptor.RequirePOST;

import com.cloudbees.plugins.credentials.CredentialsProvider;
import com.cloudbees.plugins.credentials.common.StandardListBoxModel;
import com.cloudbees.plugins.credentials.common.StandardUsernameCredentials;
import com.codescroll.plugins.controllertester.buildoption.AIExecutionOption;
import com.codescroll.plugins.controllertester.buildoption.TestExecutionOption;
import com.codescroll.plugins.controllertester.buildoption.ProjectSettingOption;
import com.codescroll.plugins.controllertester.buildoption.ReportOption;
import com.codescroll.plugins.controllertester.buildoption.SourceCodeUpdateOption;
import com.codescroll.plugins.controllertester.coverage.ct.CTPublisher;
import com.codescroll.plugins.controllertester.testresult.CTTestResultArchiver;
import com.codescroll.plugins.controllertester.util.CTLogger;
import com.codescroll.plugins.controllertester.util.Const;

import hudson.EnvVars;
import hudson.Extension;
import hudson.FilePath;
import hudson.Launcher;
import hudson.Util;
import hudson.model.AbstractBuild;
import hudson.model.AbstractProject;
import hudson.model.FreeStyleProject;
import hudson.model.Item;
import hudson.model.Queue;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.model.queue.Tasks;
import hudson.security.ACL;
import hudson.tasks.ArtifactArchiver;
import hudson.tasks.BuildStepDescriptor;
import hudson.tasks.Builder;
import hudson.util.FormValidation;
import hudson.util.ListBoxModel;
import jenkins.model.Jenkins;
import jenkins.tasks.SimpleBuildStep;

public class CTDefaultBuilder extends Builder implements SimpleBuildStep {
	
	// for Publishers
	private static final String ARTIFACT_PATTERN = "ct/report/TestReport*.*, self-healing/**, **/AI-*.zip";
	private static final String TESTRESULT_PATTERN = "ct/report/Jenkins/TestResult.xml";
	
	private static final String COVERAGE_PATTERN = "ct/report/Jenkins/CoverageResult.xml";
	
	/**
	 * Repository Option
	 */
	private String projectOption;
	
	/**
	 * Project from Local
	 */
	private String localProjectPath;
	private String localProjectMappingFilePath;
	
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
	private boolean selfHealing;
	private boolean autoCommit;
	private String retryCount;
	private boolean createTest;
	
	// AI Assistant
	private boolean codeBasedSelfHealing;
	private String codeBasedSelfHealingRetryCount;
	private boolean codeBasedTestCreation;
	private String codeBasedTestCoverageGoal;
	private String codeBasedTestRetryCount;
	private String testCreationScope;
	
	// Report Format
	private boolean htmlReport;
	private boolean pdfReport;
	
	@DataBoundConstructor
	public CTDefaultBuilder(String projectOption, String localProjectPath, String localProjectMappingFilePath,
			String projectName, boolean sourceCodeOption, String gitSourcePath, String gitSourceRootPath,
			String gitSourceBranch, String credentialsId, boolean selfHealing, boolean autoCommit, String retryCount,
			boolean createTest, boolean codeBasedSelfHealing, String codeBasedSelfHealingRetryCount, 
			boolean codeBasedTestCreation, String codeBasedTestCoverageGoal, String codeBasedTestRetryCount, 
			String testCreationScope, boolean htmlReport, boolean pdfReport) {
		this.projectOption = projectOption;
		this.localProjectPath = localProjectPath;
		this.localProjectMappingFilePath = localProjectMappingFilePath;
		this.projectName = projectName;
		this.sourceCodeOption = sourceCodeOption;
		this.gitSourcePath = gitSourcePath;
		this.gitSourceRootPath = Util.fixNull(gitSourceRootPath);
		this.gitSourceBranch = gitSourceBranch;
		this.credentialsId = credentialsId;
		this.selfHealing = selfHealing;
		this.autoCommit = autoCommit;
		this.retryCount = retryCount;
		this.createTest = createTest;
		this.codeBasedSelfHealing = codeBasedSelfHealing;
		this.codeBasedSelfHealingRetryCount = codeBasedSelfHealingRetryCount;
		this.codeBasedTestCreation = codeBasedTestCreation;
		this.codeBasedTestCoverageGoal = codeBasedTestCoverageGoal;
		this.codeBasedTestRetryCount = codeBasedTestRetryCount;
		this.testCreationScope = testCreationScope;
		this.htmlReport = htmlReport;
		this.pdfReport = pdfReport;
	}

	public String getProjectOption() { return projectOption; }
	public String getLocalProjectPath() { return localProjectPath; }
	public String getLocalProjectMappingFilePath() { return localProjectMappingFilePath; }
	public String getProjectName() { return projectName; }
	public boolean isSourceCodeOption() { return sourceCodeOption; }
	public String getGitSourcePath() { return gitSourcePath; }
	public String getGitSourceBranch() { return gitSourceBranch; }
	public String getGitSourceRootPath() { return gitSourceRootPath; }
	public String getCredentialsId() { return credentialsId; }
	public boolean isSelfHealing() { return selfHealing; }
	public boolean isAutoCommit() { return autoCommit; }
	public String getRetryCount() { return retryCount; }
	public boolean isCreateTest() { return createTest; }
	public boolean isCodeBasedSelfHealing() { return codeBasedSelfHealing; }
	public String getCodeBasedSelfHealingRetryCount() { return codeBasedSelfHealingRetryCount; }
	public boolean isCodeBasedTestCreation() { return codeBasedTestCreation; }
	public String getCodeBasedTestCoverageGoal() { return codeBasedTestCoverageGoal; }
	public String getCodeBasedTestRetryCount() { return codeBasedTestRetryCount; }
	public String getTestCreationScope() { return testCreationScope; }
	public boolean isHtmlReport() { return htmlReport; }
	public boolean isPdfReport() { return pdfReport; }
	
	@Override
	public void perform(Run<?, ?> run, FilePath workspace, EnvVars env, Launcher launcher, TaskListener listener)
			throws InterruptedException, IOException {
		
		CTCommandExecutor commandExecutor = new CTCommandExecutor(run, workspace, env, launcher, listener);
		BaseWorkPath baseWorkpath = new BaseWorkPath(workspace);

		if (run.getParent() instanceof FreeStyleProject) {	
			// typecast Run to AbstractBuild -> make possible to add publishers to a project
			AbstractBuild<?, ?> build = (AbstractBuild<?, ?>) run;
			addArtifact(build.getProject());
		}
		
		// copy toolchain related path to jenkins workspace
		// FIXME after toolchain auto-registration
		if (launcher.isUnix()) {
			copyGlobalForToolchainInformation(workspace, env);
		}
		
		ProjectSettingOption projectSettingOption = new ProjectSettingOption(projectOption, projectName, localProjectPath, localProjectMappingFilePath);
		SourceCodeUpdateOption sourceCodeSettingOption = new SourceCodeUpdateOption(sourceCodeOption, gitSourcePath, gitSourceRootPath, gitSourceBranch, credentialsId);
		TestExecutionOption generalSelfHealingOption = new TestExecutionOption(selfHealing, retryCount, autoCommit, createTest);
		boolean aiServerRegistered = Boolean.parseBoolean(env.get(Const.AI_SERVER_REGISTERED));
		if ((codeBasedSelfHealing || codeBasedTestCreation) && !aiServerRegistered) {
			listener.getLogger().println(Messages.AIExecutionOption_SkippedBecauseServerNotRegistered());
		}
		AIExecutionOption aiSettingOption = new AIExecutionOption(env.get(Const.CTPATH), codeBasedSelfHealing,
				codeBasedSelfHealingRetryCount, codeBasedTestCreation, codeBasedTestCoverageGoal,
				codeBasedTestRetryCount, testCreationScope, aiServerRegistered);
		ReportOption reportOption = new ReportOption(htmlReport, pdfReport);
		
		DefaultBuildPerformer defaultBuildPerformer = new DefaultBuildPerformer(List.of(projectSettingOption,
				sourceCodeSettingOption, generalSelfHealingOption, aiSettingOption, reportOption), listener);
		defaultBuildPerformer.performCommandExecution(run, commandExecutor, baseWorkpath);
		
		new CTLogger(listener.getLogger()).logPublishingResultsStart();
		FilePath jenkinsResultPath = new FilePath(workspace, TESTRESULT_PATTERN);
		if (!jenkinsResultPath.exists()) {
			run.setResult(Result.FAILURE);
		}
	}

	private void copyGlobalForToolchainInformation(FilePath workspace, EnvVars env) throws IOException, InterruptedException {
		String globalPath = String.join(Const.SEPARATOR,
				new FilePath(workspace.getChannel(), env.get(Const.CTPATH)).getParent().getRemote(), Const.GLOBAL);
		if (!new FilePath(workspace.getChannel(), globalPath).exists()) {
			globalPath = String.join(Const.SEPARATOR, env.get(Const.CTPATH), Const.GLOBAL);
		}
		String globalDBPath = String.join(Const.SEPARATOR, globalPath, Const.CODESCROLL, Const.ONE_ONE, Const.GLOBAL_DB);
		String parserConfigPath = String.join(Const.SEPARATOR, env.get(Const.CTPATH), Const.GLOBAL,
				Const.CODESCROLL, Const.ONE_ONE, Const.PARSER_CONFIG);
		
		String jenkinsGlobalDBPath = String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL, Const.CODESCROLL,
				Const.ONE_ONE, Const.GLOBAL_DB);
		String jenkinsGlobalParserConfigPath = String.join(Const.SEPARATOR, Const.CT, Const.GLOBAL,
				Const.CODESCROLL, Const.ONE_ONE, Const.PARSER_CONFIG);
		
		new FilePath(workspace.getChannel(), globalDBPath)
				.copyToWithPermission(new FilePath(workspace.getChannel(), jenkinsGlobalDBPath));
		new FilePath(workspace.getChannel(), parserConfigPath)
				.copyRecursiveTo(new FilePath(workspace.getChannel(), String.join(jenkinsGlobalParserConfigPath)));
	}
	
	// artifacts
	private void addArtifact(AbstractProject<?, ?> project) {
		
		// ArtifactArchiver
		if (project.getPublishersList().get(ArtifactArchiver.class) == null) {
			ArtifactArchiver artifactArchiver = new ArtifactArchiver(ARTIFACT_PATTERN);
			artifactArchiver.setOnlyIfSuccessful(true);
			artifactArchiver.setAllowEmptyArchive(true);
			project.getPublishersList().add(artifactArchiver);
		}
		
		// ct coverage
		if (project.getPublishersList().get(CTPublisher.class) == null) {
			CTPublisher ctPublisher = new CTPublisher(COVERAGE_PATTERN);
			project.getPublishersList().add(ctPublisher);
		}
		
		// TestResult
		if (project.getPublishersList().get(CTTestResultArchiver.class) == null) {
			CTTestResultArchiver cTTestResultArchiver = new CTTestResultArchiver(TESTRESULT_PATTERN);
			project.getPublishersList().add(cTTestResultArchiver);
		}
	}
	
	@Symbol("ctTestExecution")
	@Extension
	public static final class DescriptorImpl extends BuildStepDescriptor<Builder> {
		
		public DescriptorImpl() {
			load();
		}
		
		// UserRemoteConfig from Git Plugin
		@SuppressWarnings("deprecation")
		public ListBoxModel doFillCredentialsIdItems(@AncestorInPath Item project,
				@QueryParameter String gitSourcePath,
				@QueryParameter String credentialsId) {
			if (project == null && !Jenkins.get().hasPermission(Jenkins.ADMINISTER) ||
	                project != null && !project.hasPermission(Item.EXTENDED_READ)) {
	                return new StandardListBoxModel().includeCurrentValue(credentialsId);
	            }
	            if (project == null) {
	                /* Construct a fake project, suppress the deprecation warning because the
	                 * replacement for the deprecated API isn't accessible in this context. */
	                Item fakeProject = new FreeStyleProject(Jenkins.get(), "fake-" + UUID.randomUUID());
	                project = fakeProject;
	            }
	            return new StandardListBoxModel()
	                    .includeEmptyValue()
	                    .includeMatchingAs(
	                            project instanceof Queue.Task
	                                    ? Tasks.getAuthenticationOf((Queue.Task) project)
	                                    : ACL.SYSTEM,
	                            project,
	                            StandardUsernameCredentials.class,
	                            GitURIRequirementsBuilder.fromUri(gitSourcePath).build(),
	                            GitClient.CREDENTIALS_MATCHER)
	                    .includeCurrentValue(credentialsId);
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
		
		// UserRemoteConfig from Git Plugin
		@SuppressWarnings("deprecation")
		@RequirePOST
		public FormValidation doCheckCredentialsId(@AncestorInPath Item item,
										@QueryParameter String gitSourcePath,
									    @QueryParameter String credentialsId) {
			if (item == null && !Jenkins.get().hasPermission(Jenkins.ADMINISTER) ||
					item != null && !item.hasPermission(Item.EXTENDED_READ)) {
	                return FormValidation.ok();
	            }

				credentialsId = Util.fixEmptyAndTrim(credentialsId);
	            if (credentialsId == null) {
	                return FormValidation.ok();
	            }

	            gitSourcePath = Util.fixEmptyAndTrim(gitSourcePath);
	            if (gitSourcePath == null)
	            // not set, can't check
	            {
	                return FormValidation.ok();
	            }

	            if (gitSourcePath.indexOf('$') >= 0)
	            // set by variable, can't check
	            {
	                return FormValidation.ok();
	            }
	            for (ListBoxModel.Option o : CredentialsProvider
	                    .listCredentials(StandardUsernameCredentials.class, item, item instanceof Queue.Task
	                                    ? Tasks.getAuthenticationOf((Queue.Task) item)
	                                    : ACL.SYSTEM,
	                            GitURIRequirementsBuilder.fromUri(gitSourcePath).build(),
	                            GitClient.CREDENTIALS_MATCHER)) {
	                if (Objects.equals(credentialsId, o.value)) {
	                    return FormValidation.ok();
	                }
	            }
	            // no credentials available, can't check
	            return FormValidation.warning("Cannot find any credentials with id " + credentialsId);
		}
		
		@RequirePOST
		public FormValidation doCheckCodeBasedTestCoverageGoal(@QueryParameter int codeBasedTestCoverageGoal) {
			if (codeBasedTestCoverageGoal < 1 || codeBasedTestCoverageGoal > 100) {
				return FormValidation.error(Messages.CTDefaultBuilder_DescriptorImpl_errors_exceededAICoverageGoal());
			}
			return FormValidation.ok();
		}

		@RequirePOST
		public FormValidation doCheckCodeBasedTestRetryCount(@QueryParameter int codeBasedTestRetryCount) {
			return validateAIRetryCount(codeBasedTestRetryCount);
		}

		@RequirePOST
		public FormValidation doCheckCodeBasedSelfHealingRetryCount(
				@QueryParameter int codeBasedSelfHealingRetryCount) {
			return validateAIRetryCount(codeBasedSelfHealingRetryCount);
		}
		
		private FormValidation validateAIRetryCount(int codeBasedTestRetryCount) {
			if (codeBasedTestRetryCount < 1 || codeBasedTestRetryCount > 5) {
				return FormValidation.error(Messages.CTDefaultBuilder_DescriptorImpl_errors_exceededAIRetryCount());
			}
			return FormValidation.ok();
		}
		
		@Override
		public String getDisplayName() {
			return Messages.CTDefaultBuilder_DisplayName();
		}

		@Override
		public boolean isApplicable(@SuppressWarnings("rawtypes") Class<? extends AbstractProject> jobType) {
			return true;
		}
	}
	
}
