package com.codescroll.plugins.controllertester.util;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import org.jenkinsci.plugins.gitclient.Git;
import org.jenkinsci.plugins.gitclient.GitClient;
import org.jenkinsci.remoting.RoleChecker;

import com.cloudbees.plugins.credentials.CredentialsProvider;
import com.cloudbees.plugins.credentials.common.StandardUsernameCredentials;
import com.cloudbees.plugins.credentials.domains.URIRequirementBuilder;
import com.codescroll.plugins.controllertester.model.GitInfo;

import hudson.AbortException;
import hudson.EnvVars;
import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.remoting.VirtualChannel;

public class GitRepositoryUtil {
	
	private static final String GIT_EXE = "git.exe";
	private static final String ORIGIN = "origin";
	private static final int GIT_TIMEOUT = 90;
			
	// git에서 임시 디렉터리로 클론
	public static void cloneSources(GitInfo gitInfo, FilePath tempSourcesPath,  Run<?, ?> run, EnvVars env, TaskListener listener) throws IOException, InterruptedException {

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

		Git git = Git.with(listener, env).in(tempSourcesPath).using(GIT_EXE);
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
	    List<FilePath> originalCopy = new ArrayList<>(originals);

	    for (FilePath originalChildPath : originals) {
	        for (FilePath newChildPath : listToCompare) {
	            if (Objects.equals(originalChildPath.getName(), newChildPath.getName())) {
	                originalCopy.remove(originalChildPath);
	                break;
	            }
	        }
	    }

	    return originalCopy.stream().map(FilePath::getRemote).toList();
	}
	
	// import 이후에 사용할 소스코드 덮어쓰는 함수
	public static Map<FilePath, FilePath> getMappingFilePathPairs(List<FilePath> originList, List<FilePath> cloneGitSourceList) {
		if (cloneGitSourceList.isEmpty()) {
			return Map.of();
		}

		Map<String, FilePath> originSourceMap = originList.stream()
												.collect(toMap(FilePath::getName, f -> f, (k1, k2) -> k1));
		
		FilePath mostCommonPath = PathFinder.findMostCommonPath(originSourceMap, cloneGitSourceList);
		
		Map<String, FilePath> gitSourceMap = cloneGitSourceList.stream()
											.collect(groupingBy(FilePath::getName, 
													collectingAndThen(toList(), list -> PathFinder.getClosestSourcePath(mostCommonPath, list))));
    	
    	return gitSourceMap.entrySet().stream()
    	        .filter(entry -> originSourceMap.containsKey(entry.getKey()))
    	        .collect(toMap(Entry::getValue, entry -> originSourceMap.get(entry.getKey())));
    }
	
	public static void copyFilesKeyToValue(FilePath workspace, Map<FilePath, FilePath> copyMap) throws IOException, InterruptedException {
		workspace.act(new RemoteFileCallable(copyMap));
	}
	
	private GitRepositoryUtil() {}
	
	private static final class RemoteFileCallable implements FileCallable<Void> {

		private static final long serialVersionUID = 1L;
		private final Map<FilePath, FilePath> pathMap;
		
		public RemoteFileCallable(Map<FilePath, FilePath> pathMap) {
			this.pathMap = pathMap;
		}

		@Override
		public Void invoke(File f, VirtualChannel channel) throws IOException, InterruptedException {
			
			for (Entry<FilePath, FilePath> entry : pathMap.entrySet()) {
	    		entry.getKey().copyToWithPermission(entry.getValue());
	    	}
			
			return null;
		}
		
		@Override
		public void checkRoles(RoleChecker checker) throws SecurityException { /* Do not need */ }
		
	}
}
