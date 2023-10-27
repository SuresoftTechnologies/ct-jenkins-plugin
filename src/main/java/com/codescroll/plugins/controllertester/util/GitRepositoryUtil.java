package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.jenkinsci.plugins.gitclient.Git;
import org.jenkinsci.plugins.gitclient.GitClient;

import com.cloudbees.plugins.credentials.CredentialsProvider;
import com.cloudbees.plugins.credentials.common.StandardUsernameCredentials;
import com.cloudbees.plugins.credentials.domains.URIRequirementBuilder;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.model.GitInfo;

import hudson.AbortException;
import hudson.EnvVars;
import hudson.FilePath;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.TaskListener;

public class GitRepositoryUtil {
	
	private static final String GIT_EXE = "git.exe";
	private static final String ORIGIN = "origin";
			
	// git에서 임시 디렉터리로 클론
	public static void cloneSources(GitInfo gitInfo, Run<?, ?> run, EnvVars env, TaskListener listener) throws IOException, InterruptedException {

		StandardUsernameCredentials credential = CredentialsProvider.findCredentialById(
				gitInfo.credentialsId(),
				StandardUsernameCredentials.class,
				run,
				URIRequirementBuilder.fromUri(gitInfo.gitrepo()).build());

		if (credential == null || !GitClient.CREDENTIALS_MATCHER.matches(credential)) {
			run.setResult(Result.FAILURE);
			throw new AbortException("No Credential Specified");
		}

		String revName = String.join(Const.SEPARATOR, ORIGIN, gitInfo.branch());

		FilePath tempPath = PathProvider.getInstance().getTempSourcesPath();

		Git git = Git.with(listener, env).in(tempPath).using(GIT_EXE);
		GitClient client = git.getClient();
		client.addCredentials(gitInfo.gitrepo(), credential);
		client.setRemoteUrl(ORIGIN, gitInfo.gitrepo());
		client.clone(gitInfo.gitrepo(), ORIGIN, false, null);
		client.checkoutBranch(gitInfo.branch(), client.revParse(revName).getName());
	}

	public static List<String> getChangedFiles(List<FilePath> originalList, List<FilePath> newList) {
	    List<String> changedList = new ArrayList<>();
	    List<FilePath> originalCopy = new ArrayList<>(originalList);
	    List<FilePath> newCopy = new ArrayList<>(newList);

	    for (FilePath originalChildPath : originalList) {
	        for (FilePath newChildPath : newList) {
	            if (Objects.equals(originalChildPath.getName(), newChildPath.getName())) {
	                originalCopy.remove(originalChildPath);
	                newCopy.remove(newChildPath);
	            }
	        }
	    }

	    for (FilePath cleanedOriginal : originalCopy) {
	        changedList.add(cleanedOriginal.getRemote());
	    }

	    return changedList;
	}
	

	// import 이후에 사용할 소스코드 덮어쓰는 함수
	public static void updateSourceCode(String gitSourceRootPath) throws IOException, InterruptedException {

		FilePath importedSourcePath = PathProvider.getInstance().getImportedSourcePath();
		FilePath gitSourcePath = new FilePath(PathProvider.getInstance().getTempSourcesPath(), gitSourceRootPath);
		
		FilePath resolvedSourcePath = getSourceRootPath(importedSourcePath, gitSourcePath);
		if (gitSourcePath.exists()) {
			gitSourcePath.copyRecursiveTo(resolvedSourcePath);
		}
	}
	
	private static FilePath getSourceRootPath(FilePath originPath, FilePath userSourcePath) throws IOException {
    	
    	List<FilePath> originList = PathFinder.getAllChildren(originPath);
    	List<FilePath> userSourceList = PathFinder.getAllChildren(userSourcePath);

    	List<String> originCommonToken = new ArrayList<>();
    	
    	String tempChildToken;
    	String tempOriginToken;
    	int countChildren = 0;
    	for (FilePath originChildPath : originList) {
    		for (FilePath userChildPath : userSourceList) {
        		if (Objects.equals(userChildPath.getName(), originChildPath.getName())) {
        			tempChildToken = userChildPath.getRemote().replace(userSourcePath.getRemote(), Const.EMPTY);
        			countChildren = tempChildToken.length() - tempChildToken.replace(Const.REV_SEPARATOR, Const.EMPTY).length();
        			tempOriginToken = PathFinder.cutNPartsFromEnd(originChildPath.getRemote(), countChildren);
        			originCommonToken.add(tempOriginToken);
        		}
        	}
    	}
    	
    	return PathFinder.calcFrequency(originCommonToken);
    }
	
	private GitRepositoryUtil() {}
}
