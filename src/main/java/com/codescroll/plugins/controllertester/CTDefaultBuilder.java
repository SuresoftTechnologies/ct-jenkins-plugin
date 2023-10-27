package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;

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
import hudson.tasks.junit.JUnitResultArchiver;
import hudson.util.FormValidation;
import hudson.util.ListBoxModel;
import jenkins.tasks.SimpleBuildStep;

public class CTDefaultBuilder extends Builder implements SimpleBuildStep {
	
	private static final String ARTIFACT_PATTERN = "ct/report/TestReport_*.*, ct/ini/*.ini";
	private static final String COVERAGE_PATTERN = "ct/report/Jenkins/CoverageResult.xml";
	private static final String TESTRESULT_PATTERN = "ct/report/Jenkins/TestResult.xml";
	private static final String GENERAL_PROJECT = "generalProject";
	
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
	private String address;
	private String port;
	
	/**
	 * Source Code from Git
	 */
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
	public CTDefaultBuilder(String projectOption, String localProjectPath, String projectName, String address,
			String port, String gitSourcePath, String gitSourceRootPath, String gitSourceBranch, String credentialsId,
			boolean isRtvTest, boolean selfHealing, boolean autoCommit, String retryCount, boolean htmlReport,
			boolean pdfReport) {
		this.projectOption = projectOption;
		this.localProjectPath = localProjectPath;
		this.projectName = projectName;
		this.address = address;
		this.port = port;
		this.gitSourcePath = gitSourcePath;
		this.gitSourceRootPath = Util.fixNull(gitSourceRootPath);
		this.gitSourceBranch = Util.fixNull(gitSourceBranch);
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
	public String getAddress() { return address; }
	public String getPort() { return port; }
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
		PathProvider.getInstance().setWorkSpace(workspace);
		CTCommandExecutor commandExecutor = new CTCommandExecutor(env, launcher, listener);
		
		initWorkspace();
		
		ResourceFileUtil.writeLicenseInfo(env);
		
		// AbstractBuild 타입으로 Run 타입 형변환 -> 해당 타입 활용해서 job 정보를 가져오고 Publisher 추가
		AbstractBuild<?, ?> build = (AbstractBuild<?, ?>) run;
		addArtifact(build.getProject());
		
		CTProject ctProject = isGeneralProject(projectOption) ?
				 CTProject.create(localProjectPath) : CTProject.create(projectName, address, port);

		// ini 설정
		configureIni(env, ctProject.getProjectName());
		
		// import project
		commandExecutor.execute(ctProject.getImportProjectCommand());
		
		// git에서 소스코드 가져오기
		GitInfo gitInfo = new GitInfo(gitSourcePath, gitSourceRootPath, gitSourceBranch, credentialsId);
		GitRepositoryUtil.cloneSources(gitInfo, run, env, listener);
		
		// 기존 프로젝트 소스코드와 클론한 소스코드 비교해서 삭제된 파일 찾기
		List<FilePath> importedSourcePaths = PathFinder.getAllChildren(PathProvider.getInstance().getImportedSourcePath());
		List<FilePath> clonedSourcePaths = PathFinder.getAllChildren(PathProvider.getInstance().getTempSourcesPath());
		List<String> deletedList = GitRepositoryUtil.getChangedFiles(importedSourcePaths, clonedSourcePaths);
		
		// 최신 소스코드 반영
		listener.getLogger().println("Update Source Code from SCM");
		GitRepositoryUtil.updateSourceCode(gitSourceRootPath);
		
		// 기존의 프로젝트 소스코드와 덮어쓴 소스코드 비교해서 추가된 파일 찾기
		List<FilePath> replacedSourcePaths = PathFinder.getAllChildren(PathProvider.getInstance().getImportedSourcePath());
		List<String> addedList = GitRepositoryUtil.getChangedFiles(replacedSourcePaths, importedSourcePaths);
		
		if (!addedList.isEmpty() || !deletedList.isEmpty()) {
			commandExecutor.execute(new SyncSourceCommand(ctProject.getProjectName(), addedList, deletedList));
		}
		
		// execute
		commandExecutor.execute(new IniExecutionCommand(env, ctProject.getProjectName(), true, true));
		
		if (selfHealing) {
			commandExecutor.execute(new SelfHealingCommand(ctProject.getProjectName(), retryCount, autoCommit));
			commandExecutor.execute(new IniExecutionCommand(env, ctProject.getProjectName() + "_temp", false, false));
		}
	}
	
	private void initWorkspace() {
		try {
			// ctdata, ctworkspace 폴더 삭제 (global, ini, report, 임시프로젝트 경로 포함)
			PathProvider.getInstance().getCtPath().deleteRecursive();
			PathProvider.getInstance().getFloatingLicensePath().mkdirs();
			
			// ctdata, ctworkspace 생성
			PathProvider.getInstance().getIniPath().mkdirs();
			PathProvider.getInstance().getReportPath().mkdirs();
			PathProvider.getInstance().getTempProjectPath().mkdirs();
			PathProvider.getInstance().getTempSourcesPath().mkdirs();
			PathProvider.getInstance().getCtWorkspacePath().mkdirs();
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

	private void configureIni(EnvVars env, String projectName) {
		env.put(Const.NAME, projectName);
		env.put(Const.REMOTE_TARGET, String.valueOf(isRtvTest));

		String reportPath = PathProvider.getInstance().getReportPath().getRemote();
		String replacedReportPath = reportPath.replace(Const.REV_SEPARATOR, Const.SEPARATOR);
		env.put(Const.OUTPUT_DIR, replacedReportPath);
		env.put(Const.TEST_ENV_KIND, isRtvTest ? Const.TEST_ENV_KIND_RTV_OR_TARGET : Const.TEST_ENV_KIND_HOST);
		env.put(Const.HTML, String.valueOf(htmlReport));
		env.put(Const.PDF, String.valueOf(pdfReport));
	}
	
	// 아티팩트 추가 메소드
	// 보고서, ini 파일 아티팩트로 추가
	private void addArtifact(AbstractProject<?, ?> project) {
		
		// ArtifactArchiver 추가
		if (project.getPublishersList().get(ArtifactArchiver.class) == null) {
			ArtifactArchiver artifactArchiver = new ArtifactArchiver(ARTIFACT_PATTERN);
			artifactArchiver.setOnlyIfSuccessful(true);
			project.getPublishersList().add(artifactArchiver);
		}
		
		// ct coverage 추가
		if (project.getPublishersList().get(CTPublisher.class) == null) {
			CTPublisher ctPublisher = new CTPublisher();
			ctPublisher.setExecPattern(COVERAGE_PATTERN);
			project.getPublishersList().add(ctPublisher);
		}
		
		// Junit Result 추가
		if (project.getPublishersList().get(JUnitResultArchiver.class) == null) {
			JUnitResultArchiver junitArchiver = new JUnitResultArchiver(TESTRESULT_PATTERN);
			project.getPublishersList().add(junitArchiver);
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
		public FormValidation doCheckLocalProjectPath(@QueryParameter String localProjectPath) throws IOException, ServletException {
			if (localProjectPath.isEmpty()) {
            	return FormValidation.error("필수 입력란입니다.");
            }
            return FormValidation.ok();
        }
		
		@RequirePOST
		public FormValidation doCheckGitSourcePath(@AncestorInPath Item item,
										@QueryParameter String credentialsId,
										@QueryParameter String gitSourcePath
									    ) throws IOException, InterruptedException {
			return delegate.doCheckUrl(item, credentialsId, gitSourcePath);
		}
		
		@RequirePOST
		public FormValidation doCheckGitSourceBranch(@QueryParameter String gitSourceBranch) throws IOException, ServletException {
			if (gitSourceBranch.isEmpty()) {
            	return FormValidation.error("필수 입력란입니다.");
            }
            return FormValidation.ok();
        }
		
		@RequirePOST
		public FormValidation doCheckCredentialsId(@AncestorInPath Item item,
										@QueryParameter String gitSourcePath,
									    @QueryParameter String credentialsId
									    ) throws IOException, InterruptedException {
			return delegate.doCheckCredentialsId(item, gitSourcePath, credentialsId);
		}
		
		@Override
		public String getDisplayName() {
			return "Controller Tester";
		}

		@Override
		public boolean isApplicable(Class<? extends AbstractProject> jobType) {
			return true;
		}
	}
}
