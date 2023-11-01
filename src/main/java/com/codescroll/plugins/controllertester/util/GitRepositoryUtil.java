package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.jenkinsci.plugins.gitclient.CheckoutCommand;
import org.jenkinsci.plugins.gitclient.CloneCommand;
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
	private static final int GIT_TIMEOUT = 90;
			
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
		
		// init, fetch, set credentials
		client.clone_()
			.url(gitInfo.gitrepo())
			.repositoryName(ORIGIN)
			.timeout(GIT_TIMEOUT)
			.execute();
		
		// actual clone
		client.checkout()
			.branch(gitInfo.branch())
			.ref(revName)
			.timeout(GIT_TIMEOUT)
			.execute();
	}

	public static List<String> getFilesOnlyInOriginals(List<FilePath> originals, List<FilePath> listToCompare) {
	    List<String> changedList = new ArrayList<>();
	    List<FilePath> originalCopy = new ArrayList<>(originals);

	    for (FilePath originalChildPath : originals) {
	        for (FilePath newChildPath : listToCompare) {
	            if (Objects.equals(originalChildPath.getName(), newChildPath.getName())) {
	                originalCopy.remove(originalChildPath);
	            }
	        }
	    }

	    for (FilePath cleanedOriginal : originalCopy) {
	        changedList.add(cleanedOriginal.getRemote());
	    }

	    return changedList;
	}
	
	// import 이후에 사용할 소스코드 덮어쓰는 함수
	public static void updateSourceCode(List<FilePath> originList, FilePath cloneGitSourcePath) throws IOException, InterruptedException {
		List<FilePath> gitSourceFiles = PathFinder.findSourceFilesIn(cloneGitSourcePath);
    	List<String> originCommonToken = new ArrayList<>();
    	
    	String tempChildToken;
    	String tempOriginToken;
    	int countChildren = 0;
    	for (FilePath originChildPath : originList) {
    		for (FilePath userChildPath : gitSourceFiles) {
        		if (Objects.equals(userChildPath.getName(), originChildPath.getName())) {
        			tempChildToken = userChildPath.getRemote().replace(cloneGitSourcePath.getRemote(), Const.EMPTY);
        			countChildren = tempChildToken.length() - tempChildToken.replace(Const.REV_SEPARATOR, Const.EMPTY).length();
        			tempOriginToken = PathFinder.cutNPartsFromEnd(originChildPath.getRemote(), countChildren);
        			originCommonToken.add(tempOriginToken);
        		}
        	}
    	}
    	
    	FilePath resolvedSourcePath = PathFinder.calcFrequency(originCommonToken);
    	if (cloneGitSourcePath.exists()) {
    		cloneGitSourcePath.copyRecursiveTo(resolvedSourcePath);
		}
    }
	
	private GitRepositoryUtil() {}
}
