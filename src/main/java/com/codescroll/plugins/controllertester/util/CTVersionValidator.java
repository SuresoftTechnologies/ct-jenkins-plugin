package com.codescroll.plugins.controllertester.util;

import java.io.IOException;

import hudson.FilePath;

public class CTVersionValidator {
	
	/**
	 * @return 2024.12 버전 이상인지 확인
	 */
	public static boolean canUseSynchronization(FilePath ctPath) {
		try {
			UtVersion utVersion = extractUtVersion(ctPath);
			return utVersion.getMajor() >= 2025 || utVersion.getMajor() == 2024 && utVersion.getMinor() == 12;
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * @return 2025.12 버전 이상인지 확인
	 */
	public static boolean canUseCodeBasedTestCreationAndSelfHealing(FilePath ctPath) {
		try {
			UtVersion utVersion = extractUtVersion(ctPath);
			return utVersion.getMajor() >= 2026 || utVersion.getMajor() == 2025 && utVersion.getMinor() == 12;
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	private static UtVersion extractUtVersion(FilePath ctPath) throws IOException, InterruptedException {
		FilePath pluginPath = new FilePath(ctPath, "plugins");
		String utName = pluginPath.listDirectories().stream()
				.map(pluginDirectory -> pluginDirectory.getName())
				.filter(pluginDirectoryName -> pluginDirectoryName.startsWith("com.codescroll.ut_"))
				.findAny()
				.orElseThrow();
		
		String[] utVersion = (utName.split("_")[1]).split("\\.");
		return new UtVersion(Integer.valueOf(utVersion[0]), Integer.valueOf(utVersion[1]));
	}
	
	private static class UtVersion {
		
		public Integer major;
		public Integer minor;
		
		public UtVersion(Integer major, Integer minor) {
			this.major = major;
			this.minor = minor;
		}
		
		public Integer getMajor() {
			return major;
		}
		
		public Integer getMinor() {
			return minor;
		}
	}
	
	private CTVersionValidator() {}
	
}
