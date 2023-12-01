package com.codescroll.plugins.controllertester.util;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.compress.utils.Sets;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.jenkinsci.remoting.RoleChecker;

import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.remoting.VirtualChannel;
import io.jenkins.cli.shaded.org.apache.commons.io.FilenameUtils;

public class PathFinder {
	
	private static LevenshteinDistance levenshteinDistance = new LevenshteinDistance();
	private static final Set<String> SOURCE_FILE_EXTENSIONS = Sets.newHashSet("c", "cpp", "cxx", "cc", "cp", "h", "hpp", "hxx", "inl");
	
	private PathFinder() {	}
	
	public static FilePath findMostCommonPath(Map<String, FilePath> originSourceMap, List<FilePath> gitSourcePaths) {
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
	
	public static FilePath getClosestSourcePath(FilePath commonPath, List<FilePath> duplicateNamedSourcePath) {
		return duplicateNamedSourcePath.stream()
				.min(Comparator.comparingInt(sourcePath -> levenshteinDistance.apply(commonPath.getRemote(), sourcePath.getRemote())))
				.orElseThrow(IllegalArgumentException::new);
	}
	
	public static List<FilePath> findSourceFilesIn(FilePath topDir) {
		try {
			return topDir.act(new RemoteFileCallable());
		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
		return List.of(topDir);
	}
	
	public static String cutNPartsFromEnd(String path, int n) {
        String[] parts = path.replace(Const.REV_SEPARATOR, Const.SEPARATOR).split(Const.SEPARATOR);
        if (n >= parts.length) {
            return Const.EMPTY;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length - n; i++) {
            result.append(parts[i]);
            if (i < parts.length - n - 1) {
                result.append(Const.SEPARATOR);
            }
        }
        return result.toString();
    }
	
	public static FilePath calcFrequency(List<String> originSourceToken) {
		Map<String, Integer> frequency = new HashMap<>();
		
		for (String token : originSourceToken) {
			frequency.put(token, frequency.getOrDefault(token, 0) + 1);
		}
		
		int maxFrequency = 0;
		String maxFrequencyPath = Const.EMPTY;

        for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
            if (entry.getValue() > maxFrequency) {
                maxFrequency = entry.getValue();
                maxFrequencyPath = entry.getKey();
            }
        }

        return new FilePath(new File(maxFrequencyPath));
	}
	
	private static final class RemoteFileCallable implements FileCallable<List<FilePath>> {

		private static final long serialVersionUID = 1L;

		@Override
		public List<FilePath> invoke(File f, VirtualChannel channel) throws IOException, InterruptedException {
			
			FilePath topDir = new FilePath(f);
			Path topDirPath = Paths.get(topDir.getRemote());
			
			if (!Files.isDirectory(topDirPath)) {
				throw new IOException("Git Source path is incorrect.");
			}
			
			return Files.walk(topDirPath)
					.filter(Files::isRegularFile)
					.filter(filePath -> {
						String extension = FilenameUtils.getExtension(filePath.toString());
						return SOURCE_FILE_EXTENSIONS.contains(extension);
					})
					.map(path -> new FilePath(path.toFile()))
					.toList();
			
		}
		
		@Override
		public void checkRoles(RoleChecker checker) throws SecurityException { /* Do not need */ }
		
	}
}
