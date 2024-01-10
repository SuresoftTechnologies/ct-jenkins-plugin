package com.codescroll.plugins.controllertester.model;

public class GitInfo {
	private String gitrepo;
	private String repoRoot;
	private String branch;
	private String credentialsId;
	
	public GitInfo(String gitrepo, String repoRoot, String branch, String credentialsId) {
		this.gitrepo = gitrepo;
		this.repoRoot = repoRoot;
		this.branch = branch;
		this.credentialsId = credentialsId;
	}
	
	public String getGitrepo() {
		return gitrepo;
	}
	
	public String getRepoRoot() {
		return repoRoot;
	}
	
	public String getBranch() {
		return branch;
	}
	
	public String getCredentialsId() {
		return credentialsId;
	}
}
