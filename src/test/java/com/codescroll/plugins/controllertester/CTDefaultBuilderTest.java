package com.codescroll.plugins.controllertester;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.LoggerRule;

import hudson.model.FreeStyleProject;
import hudson.model.labels.LabelAtom;
import hudson.slaves.DumbSlave;

public class CTDefaultBuilderTest {

	@ClassRule
	public static JenkinsRule jenkins = new JenkinsRule();

	@Rule
	public LoggerRule logger = new LoggerRule();

	@Test
	public void testCt() throws Exception {
		
		// Creating the agent with a specific label
		LabelAtom testingLabel = new LabelAtom("ctAgent");
		DumbSlave agent = jenkins.createSlave(testingLabel);
		
		// Connecting the agent
		jenkins.waitOnline(agent);
		
		// Creating FreeStyleProject
		FreeStyleProject project = jenkins.createFreeStyleProject();
		project.setAssignedLabel(testingLabel);
		
		// Setting wrapper
		CTBuildWrapper newWrapper = new CTBuildWrapper("D:/CodeScroll", "127.0.0.1", "13000", "FLOATING", "2", "1.1.1.1", "8080");
		project.getBuildWrappersList().add(newWrapper);
		
		// Setting builder
		CTDefaultBuilder newBuilder = new CTDefaultBuilder("generalProject", "C:/data", "my_team_project", true,
				"https://github.com/", "root", "my_branch", "id", false, false, false, "10", false, true);
		project.getBuildersList().add(newBuilder);
		jenkins.submit(jenkins.createWebClient().getPage(project,"configure").getFormByName("config"));
		
		// checking the submitted form for wrapper
		Assert.assertEquals("D:/CodeScroll", newWrapper.getCtPath());
		Assert.assertEquals("127.0.0.1", newWrapper.getTeamAddress());
		Assert.assertEquals("13000", newWrapper.getTeamPort());
		Assert.assertEquals("FLOATING", newWrapper.getLicenseOption());
		Assert.assertEquals("2", newWrapper.getServerOs());
		Assert.assertEquals("1.1.1.1", newWrapper.getServerIp());
		Assert.assertEquals("8080", newWrapper.getPort());
		
		// checking the submitted form for builder
		Assert.assertEquals("generalProject", newBuilder.getProjectOption());
		Assert.assertEquals("C:/data", newBuilder.getLocalProjectPath());
		Assert.assertEquals("my_team_project", newBuilder.getProjectName());
		Assert.assertEquals(true, newBuilder.isSourceCodeOption());
		Assert.assertEquals("https://github.com/", newBuilder.getGitSourcePath());
		Assert.assertEquals("root", newBuilder.getGitSourceRootPath());
		Assert.assertEquals("my_branch", newBuilder.getGitSourceBranch());
		Assert.assertEquals("id", newBuilder.getCredentialsId());
		Assert.assertEquals(false, newBuilder.isRtvTest());
		Assert.assertEquals(false, newBuilder.isSelfHealing());
		Assert.assertEquals(false, newBuilder.isAutoCommit());
		Assert.assertEquals("10", newBuilder.getRetryCount());
		Assert.assertEquals(false, newBuilder.isHtmlReport());
		Assert.assertEquals(true, newBuilder.isPdfReport());
	}
}
