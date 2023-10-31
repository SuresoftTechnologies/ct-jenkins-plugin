package com.codescroll.plugins.controllertester.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.compress.utils.Sets;

import hudson.FilePath;
import io.jenkins.cli.shaded.org.apache.commons.io.FilenameUtils;

public class PathFinder {
	
	private static final Set<String> SOURCE_FILE_EXTENSIONS = Sets.newHashSet("c", "cpp", "cxx", "cc", "cp", "h", "hpp", "hxx", "inl");
	
	private PathFinder() {	}
	
	public static List<FilePath> findSourceFilesIn(FilePath topDir) throws IOException {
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
	
}
