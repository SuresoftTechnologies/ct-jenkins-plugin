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
		
		FreeStyleProject project = jenkins.createFreeStyleProject();
		project.setAssignedLabel(testingLabel);
		
		CTDefaultBuilder newBuilder = new CTDefaultBuilder("generalProject", "C:/data", "my_team_project",
				"10.10.10.10", "10", "https://github.com/", "root", "my_branch", "id", false, false, false, "10", false,
				true);
		project.getBuildersList().add(newBuilder);
		jenkins.submit(jenkins.createWebClient().getPage(project,"configure").getFormByName("config"));
		
		// checking the submitted form
		Assert.assertEquals("generalProject", newBuilder.getProjectOption());
		Assert.assertEquals("C:/data", newBuilder.getLocalProjectPath());
		Assert.assertEquals("my_team_project", newBuilder.getProjectName());
		Assert.assertEquals("10.10.10.10", newBuilder.getAddress());
		Assert.assertEquals("10", newBuilder.getPort());
		Assert.assertEquals("https://github.com/", newBuilder.getGitSourcePath());
		Assert.assertEquals("root", newBuilder.getGitSourceRootPath());
		Assert.assertEquals("my_branch", newBuilder.getGitSourceBranch());
		Assert.assertEquals("id", newBuilder.getCredentialsId());
		Assert.assertEquals(false, newBuilder.getRtvTest());
		Assert.assertEquals(false, newBuilder.getSelfHealing());
		Assert.assertEquals(false, newBuilder.getAutoCommit());
		Assert.assertEquals("10", newBuilder.getRetryCount());
		Assert.assertEquals(false, newBuilder.getHtmlReport());
		Assert.assertEquals(true, newBuilder.getPdfReport());
	}
}
