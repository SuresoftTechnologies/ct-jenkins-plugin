package com.codescroll.plugins.util;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.controllertester.util.Const;

import hudson.FilePath;
import hudson.model.FreeStyleProject;
import hudson.model.labels.LabelAtom;
import hudson.slaves.DumbSlave;

public class TestUtils {
		
	public static FreeStyleProject createProject(JenkinsRule jenkins) throws Exception {

		// Creating the agent with a specific label
		DumbSlave agent;
		FreeStyleProject project = null;
		LabelAtom testingLabel = new LabelAtom(TestConst.AGENT);
		
		agent = jenkins.createSlave(testingLabel);
		// Connecting the agent
		jenkins.waitOnline(agent);
		
		// Creating FreeStyleProject
		project = jenkins.createFreeStyleProject(TestConst.PROJECT_NAME);
		project.setAssignedLabel(testingLabel);
			
		return project;		
	}
	
	public static List<FilePath> stringsToFilePaths(List<String> fileList) {
		return fileList
				.stream()
				.map(r -> new FilePath(new File(r)))
				.collect(Collectors.toList());
	}
	
	public static boolean checkValidQuote(String target) {
		int singleQuoteCount = target.length() - target.replace(Const.SINGLE_QUOTE, Const.EMPTY).length();
		int doubleQuoteCount = target.length() - target.replace(Const.DOUBLE_QUOTE, Const.EMPTY).length();
		
		return (singleQuoteCount % 2 == 0) && (doubleQuoteCount % 2 == 0);
	}
}
