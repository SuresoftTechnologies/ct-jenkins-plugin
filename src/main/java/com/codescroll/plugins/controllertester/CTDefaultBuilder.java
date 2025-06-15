package com.codescroll.plugins.controllertester;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.jenkinsci.Symbol;
import org.jenkinsci.plugins.gitclient.GitClient;
import org.jenkinsci.plugins.gitclient.GitURIRequirementsBuilder;
import org.jenkinsci.remoting.RoleChecker;
import org.kohsuke.stapler.AncestorInPath;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.QueryParameter;
import org.kohsuke.stapler.interceptor.RequirePOST;

import com.cloudbees.plugins.credentials.CredentialsProvider;
import com.cloudbees.plugins.credentials.common.StandardListBoxModel;
import com.cloudbees.plugins.credentials.common.StandardUsernameCredentials;
import com.codescroll.plugins.controllertester.command.CommandHandler;
import com.codescroll.plugins.controllertester.command.CommandHandler.IniOption;
import com.codescroll.plugins.controllertester.coverage.ct.CTPublisher;
import com.codescroll.plugins.controllertester.model.CTProject;
import com.codescroll.plugins.controllertester.model.GitInfo;
import com.codescroll.plugins.controllertester.model.MappingFile;
import com.codescroll.plugins.controllertester.testresult.CTTestResultArchiver;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.GitRepositoryUtil;
import com.codescroll.plugins.controllertester.util.PathFinder;
import com.codescroll.plugins.controllertester.util.ResourceFileUtil;

import hudson.EnvVars;
import hudson.Extension;
import hudson.FilePath;
import hudson.FilePath.FileCallable;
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
import hudson.remoting.VirtualChannel;
import hudson.security.ACL;
import hudson.tasks.ArtifactArchiver;
import hudson.tasks.BuildStepDescriptor;
import hudson.tasks.Builder;
import hudson.util.FormValidation;
import hudson.util.ListBoxModel;
import jenkins.model.Jenkins;
import jenkins.tasks.SimpleBuildStep;

public class CTDefaultBuilder extends Builder implements SimpleBuildStep {
	
	// for toString()
	private static final String LOG_READY_FOR_TEST = "=============== READY FOR TEST ===============";
	private static final String LOG_BUILD_START = "=============== BUILD START ===============";
	private static final String ITEM_PROJECT_TYPE = "Project Type:";
	private static final String ITEM_GENERAL = "General";
	private static final String ITEM_TEAM = "Team";
	private static final String ITEM_PROJECT_PATH = "Project Path:";
	private static final String ITEM_PROJECT_MAPPING_FILE_PATH = "> Mapping File Path:";
	private static final String ITEM_PROJECT_NAME = "Project Name:";
	private static final String ITEM_UPDATE_SOURCE_CODE = "Update Source Code:";
	private static final String ITEM_GIT_REMOTE_URL = "> Git Remote URL:";
	private static final String ITEM_ROOT_DIRECTORY = "> Root Directory:";
	private static final String ITEM_BRANCH = "> Branch:";
	private static final String ITEM_SELF_HEALING = "Self-healing:";
	private static final String ITEM_AUTO_COMMIT = "> Auto-Commit:";
	private static final String ITEM_RETRY_COUNT = "> Retry Count:";
	private static final String ITEM_HTML_REPORT = "HTML Report:";
	private static final String ITEM_PDF_REPORT = "PDF Report:";
	
	private static final String LOG_UPDATE_SOURCE_CODE = "=============== UPDATE SOURCE CODE ===============";
	private static final String LOG_EXECUTE_TEST = "=============== EXECUTE TEST ===============";
	private static final String LOG_SYNCHRONIZE_SOURCE_CODE = "=============== SYNCHRONIZE SOURCE CODE ===============";
	private static final String LOG_PUBLISHING_RESULTS = "=============== PUBLISH RESULTS ===============";
	
	private static final String GENERAL_PROJECT = "generalProject";
	
	// for Publishers
	private static final String ARTIFACT_PATTERN = "ct/report/TestReport*.*, self-healing/**";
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
	
	// Report Format
	private boolean htmlReport;
	private boolean pdfReport;
	
	@DataBoundConstructor
	public CTDefaultBuilder(String projectOption, String localProjectPath, String localProjectMappingFilePath,
			String projectName, boolean sourceCodeOption, String gitSourcePath, String gitSourceRootPath,
			String gitSourceBranch, String credentialsId, boolean selfHealing, boolean autoCommit, String retryCount,
			boolean createTest, boolean htmlReport, boolean pdfReport) {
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
	public boolean isHtmlReport() { return htmlReport; }
	public boolean isPdfReport() { return pdfReport; }
	
	@Override
	public void perform(Run<?, ?> run, FilePath workspace, EnvVars env, Launcher launcher, TaskListener listener)
			throws InterruptedException, IOException {
		
		listener.getLogger().println(this.toString());
		
		CTCommandExecutor commandExecutor = new CTCommandExecutor(env, launcher, listener);
		BaseWorkPath baseWorkpath = new BaseWorkPath(workspace);
		
		baseWorkpath.initWorkspace();
		
		ResourceFileUtil.writeLicenseInfo(baseWorkpath.getFloatingLicensePath(), env);

		if (run.getParent() instanceof FreeStyleProject) {			
			// typecast Run to AbstractBuild -> make possible to add publishers to a project
			AbstractBuild<?, ?> build = (AbstractBuild<?, ?>) run;
			addArtifact(build.getProject());
		}
		
		// copy toolchain related path to jenkins workspace
		// FIXME after toolchain auto-registration
		if (launcher.isUnix()) {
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
		
		// 사용자가 입력한 mapping file 경로가 있을 경우 임시로 복사해둔 mapping file 경로를 사용
		MappingFile resolvedMappingFile = new MappingFile(workspace, localProjectMappingFilePath);
		CTProject ctProject = isGeneralProject(projectOption) ?
				CTProject.create(workspace, localProjectPath, localProjectMappingFilePath.isBlank() ? localProjectMappingFilePath : resolvedMappingFile.getTempMappingFilePath().getRemote())
				: CTProject.create(workspace, projectName, env.get(Const.TEAM_ADDRESS), env.get(Const.TEAM_PORT));
		
		CommandHandler commandHandler = ctProject.getCommandHandler();
		
		// set ini
		configureIni(env, ctProject.getProjectName(), baseWorkpath.getReportPath());
		
		// import project
		commandExecutor.execute(ctProject.getImportProjectCommand());
		
		boolean canUseSynchronization = canUseSynchronization(new FilePath(workspace.getChannel(), env.get(Const.CTPATH)));
		
		if (sourceCodeOption) {
			// clone sources from Git
			listener.getLogger().println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_UPDATE_SOURCE_CODE, Const.BLANK));
			GitInfo gitInfo = new GitInfo(gitSourcePath, gitSourceRootPath, gitSourceBranch, credentialsId);
			GitRepositoryUtil.cloneSources(gitInfo, baseWorkpath.getTempSourcesPath(), run, env, listener);
			
			// update project sources to new sources
			FilePath cloneGitSourcePath = new FilePath(baseWorkpath.getTempSourcesPath(), gitSourceRootPath);
			if (canUseSynchronization) {
				FilePath targetSourcePath = localProjectMappingFilePath.isBlank()
						? ctProject.getImportedSourcePath().listDirectories().get(0)
								: resolvedMappingFile.getTargetSourceRoot();
				targetSourcePath.deleteRecursive();
				cloneGitSourcePath.copyRecursiveTo(targetSourcePath);
			} else {				
				// compare project sources with new sources to get deleted files
				List<FilePath> importedSourceFiles = localProjectMappingFilePath.isBlank()
						? ctProject.getImportedSourceFiles() // 소스 코드 포함해서 가져올 경우
						: resolvedMappingFile.getTargetSourceRoot().act(new FileCallable<List<FilePath>>() {
							private static final long serialVersionUID = 3547465400448009742L;

							@Override
							public List<FilePath> invoke(File file, VirtualChannel channel)
									throws IOException, InterruptedException {
								// mapping file을 쓰지 않는 경우, 대상 소스 루트의 모든 파일을 리스팅
								return FileUtils.listFiles(file, null, true).stream()
										.map(sourceFile -> new FilePath(file))
										.collect(Collectors.toList());
							}

							@Override
							public void checkRoles(RoleChecker checker) throws SecurityException {
								// do nothing
							}
						});
				List<FilePath> clonedSourceFiles = PathFinder.findSourceFilesIn(baseWorkpath.getTempSourcesPath());
				List<String> deletedList = GitRepositoryUtil.getFilesOnlyInOriginals(importedSourceFiles, clonedSourceFiles);
				
				List<FilePath> clonedSourceFilesWithRoot = PathFinder.findSourceFilesIn(cloneGitSourcePath);
				GitRepositoryUtil.copyFilesKeyToValue(GitRepositoryUtil.getMappingFilePathPairs(importedSourceFiles, clonedSourceFilesWithRoot));
				
				// compare project sources with new sources to get added files
				List<String> addedList = GitRepositoryUtil.getFilesOnlyInOriginals(clonedSourceFilesWithRoot, importedSourceFiles);
				
				if (!addedList.isEmpty() || !deletedList.isEmpty()) {
					listener.getLogger().println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_SYNCHRONIZE_SOURCE_CODE, Const.BLANK));
					commandExecutor.execute(commandHandler.getSyncSourceCommand(addedList, deletedList));
				}
			}
		}
		
		listener.getLogger().println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_EXECUTE_TEST, Const.BLANK));
		
		// self-healing
		if (selfHealing) {
			IniOption executionOption = sourceCodeOption
					? IniOption.getDefault().envVars(env).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(env).analyze().testExecution();
			
			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));
			
			// self-healing
			commandExecutor.execute(commandHandler.getSelfHealingCommand(retryCount, autoCommit));

			if (commandHandler.getSelfHealedProjectPath().exists()) {
				commandExecutor.execute(commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(env).selfHealing()));
				run.addAction(new CTSelfHealingAction(workspace));
			}
			
			if (createTest && canUseSynchronization) {
				// 새로운 함수에 테스트를 만들기를 원하는 경우 셀프힐링까지 모두 완료된 상태에서 테스트를 생성하고 실행
				commandExecutor.execute(commandHandler.getIniExecutionCommand(IniOption.getDefault().envVars(env).createTest().testExecution()));
			}
		} else {
			// 셀프 힐링을 하지 않는 경우, sync -> 분석 -> 테스트 생성 -> 실행 한 번에
			IniOption executionOption = sourceCodeOption
					? IniOption.getDefault().envVars(env).synchronize().analyze().testExecution()
					: IniOption.getDefault().envVars(env).analyze().testExecution();
			executionOption = createTest ? executionOption.createTest() : executionOption;
			// execute
			commandExecutor.execute(commandHandler.getIniExecutionCommand(executionOption));
		}
		
		listener.getLogger().println(String.join(Const.NEXT_LINE, Const.BLANK, LOG_PUBLISHING_RESULTS, Const.BLANK));
		
		FilePath jenkinsResultPath = new FilePath(workspace, TESTRESULT_PATTERN);
		if (!jenkinsResultPath.exists()) {
			run.setResult(Result.FAILURE);
		}
	}

	private boolean isGeneralProject(String projectOption) {
		return projectOption.equals(GENERAL_PROJECT);
	}

	private void configureIni(EnvVars env, String projectName, FilePath reportPath) {
		env.put(Const.NAME, projectName);

		String replacedReportPath = reportPath.getRemote().replace(Const.REV_SEPARATOR, Const.SEPARATOR);
		env.put(Const.OUTPUT_DIR, replacedReportPath);
		env.put(Const.HTML, String.valueOf(htmlReport));
		env.put(Const.PDF, String.valueOf(pdfReport));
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
	
	/**
	 * @param ctPath
	 * @return 2024.12 버전 이상인지 확인
	 */
	private boolean canUseSynchronization(FilePath ctPath) {
		try {
			FilePath pluginPath = new FilePath(ctPath, "plugins");
			String utName = pluginPath.listDirectories().stream()
					.map(pluginDirectory -> pluginDirectory.getName())
					.filter(pluginDirectoryName -> pluginDirectoryName.startsWith("com.codescroll.ut_"))
					.findAny()
					.orElseThrow();
			
			String[] utVersion = (utName.split("_")[1]).split("\\.");
			Integer majorVersion = Integer.valueOf(utVersion[0]);
			Integer minorVersion = Integer.valueOf(utVersion[1]);
			
			return majorVersion >= 2025 || majorVersion == 2024 && minorVersion == 12;
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			return false;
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
		
		@Override
		public String getDisplayName() {
			return Messages.CTDefaultBuilder_DisplayName();
		}

		@Override
		public boolean isApplicable(@SuppressWarnings("rawtypes") Class<? extends AbstractProject> jobType) {
			return true;
		}
	}
	
	@Override
	public String toString() {
		
		/*
		 * e.g.,)
		 * 
		 * =============== READY FOR TEST ===============

			Project Type: General
			Project Path: C:\~
			> Mapping File Path: C:\~
			Update Source Code: true
			 > Git Remote URL: git@~
			 > Root Directory: root/src
			 > Branch: master
			Self-healing : true
			 > Auto-Commit: false
			 > Self-Healing Retry Count: 5
			HTML Report: true
			PDF Report: false
			
			=============== BUILD START ===============
		 * 
		 * e.g.,)
		 * 
		 * =============== READY FOR TEST ===============

			Project Type: Team
			Project Name: Test
			Update Source Code: true
			 > Git Remote URL: git@~
			 > Root Directory: root/src
			 > Branch: master
			Self-healing : true
			 > Auto-Commit: false
			 > Self-Healing Retry Count: 5
			HTML Report: true
			PDF Report: false
			
			=============== BUILD START ===============

		 */
		String projectType = String.join(Const.BLANK, ITEM_PROJECT_TYPE, isGeneralProject(projectOption) ? ITEM_GENERAL : ITEM_TEAM);
		String projectInfo = String.join(Const.BLANK,
				isGeneralProject(projectOption) ? String.join(Const.BLANK, ITEM_PROJECT_PATH, localProjectPath)
						: String.join(Const.BLANK, ITEM_PROJECT_NAME, projectName));
		if (!localProjectMappingFilePath.isBlank()) {
			projectInfo += Const.NEXT_LINE;
			projectInfo = String.join(Const.BLANK, ITEM_PROJECT_MAPPING_FILE_PATH, localProjectMappingFilePath);
		}
		
		String gitInfo;
		if (sourceCodeOption) {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeOption), Const.NEXT_LINE,
					ITEM_GIT_REMOTE_URL, gitSourcePath, Const.NEXT_LINE, ITEM_ROOT_DIRECTORY, gitSourceRootPath, Const.NEXT_LINE, ITEM_BRANCH,
					gitSourceBranch);
		} else {
			gitInfo = String.join(Const.BLANK, ITEM_UPDATE_SOURCE_CODE, String.valueOf(sourceCodeOption));
		}
		
		String projectSelfHealing;
		if (selfHealing) {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(selfHealing), Const.NEXT_LINE,
					ITEM_AUTO_COMMIT, String.valueOf(autoCommit), Const.NEXT_LINE, ITEM_RETRY_COUNT, retryCount);
		} else {
			projectSelfHealing = String.join(Const.BLANK, ITEM_SELF_HEALING, String.valueOf(selfHealing));
		}
		
		String projectHtmlReport = String.join(Const.BLANK, ITEM_HTML_REPORT, String.valueOf(htmlReport));
		String projectPdfReport = String.join(Const.BLANK, ITEM_PDF_REPORT, String.valueOf(pdfReport));
		
		return String.join(Const.NEXT_LINE, Const.BLANK, LOG_READY_FOR_TEST, Const.BLANK, projectType, projectInfo, gitInfo,
				projectSelfHealing, projectHtmlReport, projectPdfReport, Const.BLANK, LOG_BUILD_START, Const.BLANK);
	}
}
