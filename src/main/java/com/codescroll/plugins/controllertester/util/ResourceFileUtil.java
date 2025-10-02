package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.Util;

public class ResourceFileUtil {
	
	private static final String INI_RESOURCE_PATH = "/ini/sample_cli.ini";

	private static class ResourceInfo {
		
		private String resourcePath;
		private FilePath targetPath;
		private Map<String, String> keyValue;
		
		public ResourceInfo(String resourcePath, FilePath targetPath, Map<String, String> keyValue) {
			this.resourcePath = resourcePath;
			this.targetPath = targetPath;
			this.keyValue = keyValue;
		}
		
		public String getResourcePath() {
			return resourcePath;
		}
		
		public FilePath getTargetPath() {
			return targetPath;
		}
		
		public Map<String, String> getKeyValue() {
			return keyValue;
		}
	}
	
	public static void writeIniInfo(FilePath iniTemplateFile, EnvVars env, String projectName, boolean synchronize,
			boolean analyze, boolean createTest, boolean testExecution) {
		env.put(Const.NAME, projectName);
		env.put(Const.SYNCHRONIZE, String.valueOf(synchronize));
		env.put(Const.ANALYSIS, String.valueOf(analyze));
		env.put(Const.CREATE_TEST, String.valueOf(createTest));
		env.put(Const.RUN_TEST, String.valueOf(testExecution));
		
		writeIniInfo(iniTemplateFile, env);
	}
	
	// ini 쓰기
	private static void writeIniInfo(FilePath iniTemplateFile, EnvVars env) {
		Map<String, String> iniInfo = new HashMap<>();
		iniInfo.put(Const.NAME, env.get(Const.NAME));
		iniInfo.put(Const.SYNCHRONIZE, env.get(Const.SYNCHRONIZE));
		iniInfo.put(Const.ANALYSIS, env.get(Const.ANALYSIS));
		iniInfo.put(Const.CREATE_TEST, env.get(Const.CREATE_TEST));
		iniInfo.put(Const.RUN_TEST, env.get(Const.RUN_TEST));
		iniInfo.put(Const.OUTPUT_DIR, env.get(Const.OUTPUT_DIR));
		iniInfo.put(Const.HTML, env.get(Const.HTML));
		iniInfo.put(Const.PDF, env.get(Const.PDF));

		ResourceInfo iniResourceInfo = new ResourceInfo(INI_RESOURCE_PATH, iniTemplateFile, iniInfo);
		writeResource(iniResourceInfo);
	}

	// 리소스 파일 작성 후 복사
	private static void writeResource(ResourceInfo resourceInfo) {
		// 리소스 읽어오기
		String resourcePath = resourceInfo.getResourcePath();

		String line = Const.EMPTY;
		try (InputStream is = ResourceFileUtil.class.getResourceAsStream(resourcePath);
				Scanner scanner = new Scanner(is).useDelimiter("\\A")) {
			line = scanner.next();
		} catch (IOException e) {
			e.printStackTrace();
		}

		// replace 해서 저장
		Map<String, String> resourceInfoMap = resourceInfo.getKeyValue();
		try (OutputStream os = resourceInfo.getTargetPath().write()) {

			for (Map.Entry<String, String> arg : resourceInfoMap.entrySet()) {
				line = line.replace(arg.getKey(), Util.fixNull(arg.getValue()));
			}

			os.write(line.getBytes(StandardCharsets.UTF_8));

		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}

	}
	
	private ResourceFileUtil() {}
}
