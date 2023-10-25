package com.codescroll.plugins.controllertester.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hudson.FilePath;

public class PathFinder {
	
	private PathFinder() {	
	}
	
	public static List<FilePath> getAllChildren(FilePath parent) throws IOException, InterruptedException {
    	List<FilePath> allChildren = new ArrayList<>();
        for (FilePath child : parent.list()) {
            allChildren.add(child);
            allChildren.addAll(getAllChildren(child));
        }
        return allChildren;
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
