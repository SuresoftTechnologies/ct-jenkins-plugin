package com.codescroll.plugins.controllertester.util;

import static java.util.stream.Collectors.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import org.apache.commons.text.similarity.LevenshteinDistance;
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
	
	private static LevenshteinDistance levenshteinDistance = new LevenshteinDistance();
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
	public static void updateSourceCode(List<FilePath> originList, FilePath cloneGitSourcePath) throws IOException, InterruptedException {
		List<FilePath> gitSourceFiles = PathFinder.findSourceFilesIn(cloneGitSourcePath);
		if (gitSourceFiles.isEmpty()) {
			return;
		}

		Map<String, FilePath> originSourceMap = originList.stream()
												.collect(toMap(FilePath::getName, f -> f, (k1, k2) -> k1));
		
		FilePath mostCommonPath = findMostCommonPath(originSourceMap, gitSourceFiles);
		
		Map<String, FilePath> gitSourceMap = gitSourceFiles.stream()
											.collect(groupingBy(FilePath::getName, 
													collectingAndThen(toList(), list -> getClosestSourcePath(mostCommonPath, list))));
		   	
		// key: src, value: dst
    	Map<FilePath, FilePath> copyMap = gitSourceMap.entrySet().stream()
						    	        .filter(entry -> originSourceMap.containsKey(entry.getKey()))
						    	        .collect(toMap(Entry::getValue, entry -> originSourceMap.get(entry.getKey())));
    	
    	for (Entry<FilePath, FilePath> entry : copyMap.entrySet()) {
    		entry.getKey().copyToWithPermission(entry.getValue());
    	}
    }
	
	private static FilePath findMostCommonPath(Map<String, FilePath> originSourceMap, List<FilePath> gitSourcePaths) {
		Map<FilePath, Long> collect = gitSourcePaths.stream()
									.filter(path -> originSourceMap.containsKey(path.getName()))
									.map(FilePath::getParent)
									.collect(groupingBy(path -> path, counting()));
									
		return collect.entrySet()
				.stream()
				.max(Entry.comparingByValue())
				.map(Entry::getKey)
				.orElse(gitSourcePaths.get(0).getParent()); // originSourcePaths가 empty인 경우
	}
	
	private static FilePath getClosestSourcePath(FilePath commonPath, List<FilePath> duplicateNamedSourcePath) {
		return duplicateNamedSourcePath.stream()
				.min(Comparator.comparingInt(sourcePath -> levenshteinDistance.apply(commonPath.getRemote(), sourcePath.getRemote())))
				.orElseThrow(IllegalArgumentException::new);
	}
	
	private GitRepositoryUtil() {}
}
