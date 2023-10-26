package com.codescroll.plugins.controllertester.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.codescroll.plugins.controllertester.PathProvider;

import hudson.EnvVars;
import hudson.FilePath;

public class ResourceFileUtil {
	
	private static final String CSUT_LIC_PROPERTIES = "csut_lic.properties";
	private static final String INI_RESOURCE_PATH = "/ini/sample_cli.ini";
	private static final String FLOATING_LICENSE_RESOURCE_PATH = "/lic/csut_lic.properties";

	private record ResourceInfo(String resourcePath, FilePath targetPath, Map<String, String> keyValue) { }
	
	public static void writeIniInfo(EnvVars env, String projectName, boolean analysis, boolean runTest) {
		env.put(Const.NAME, projectName);
		env.put(Const.ANALYSIS, String.valueOf(analysis));
		env.put(Const.RUN_TEST, String.valueOf(runTest));
		
		writeIniInfo(env);
	}
	
	// ini 쓰기
	private static void writeIniInfo(EnvVars env) {
		Map<String, String> iniInfo = new HashMap<>();
		iniInfo.put(Const.NAME, env.get(Const.NAME));
		iniInfo.put(Const.ANALYSIS, env.get(Const.ANALYSIS));
		iniInfo.put(Const.RUN_TEST, env.get(Const.RUN_TEST));
		iniInfo.put(Const.REMOTE_TARGET, env.get(Const.REMOTE_TARGET));
		iniInfo.put(Const.OUTPUT_DIR, env.get(Const.OUTPUT_DIR));
		iniInfo.put(Const.HTML, env.get(Const.HTML));
		iniInfo.put(Const.PDF, env.get(Const.PDF));

		FilePath iniFilePath = PathProvider.getInstance().getIniTemplateFile();
		ResourceInfo iniResourceInfo = new ResourceInfo(INI_RESOURCE_PATH, iniFilePath, iniInfo);
		writeResource(iniResourceInfo);
	}

	// 라이선스 쓰기
	public static void writeLicenseInfo(EnvVars env) {
		Map<String, String> licInfo = new HashMap<>();
		licInfo.put(Const.SERVER_IP, env.get(Const.SERVER_IP));
		licInfo.put(Const.SERVER_OS, env.get(Const.SERVER_OS));
		licInfo.put(Const.PORT, env.get(Const.PORT));
		licInfo.put(Const.LICENSE_TYPE, env.get(Const.LICENSE_TYPE));

		FilePath licFilePath = new FilePath(PathProvider.getInstance().getFloatingLicensePath(), CSUT_LIC_PROPERTIES);
		ResourceInfo licResourceInfo = new ResourceInfo(FLOATING_LICENSE_RESOURCE_PATH, licFilePath, licInfo);
		writeResource(licResourceInfo);

	}

	// 리소스 파일 작성 후 복사
	private static void writeResource(ResourceInfo resourceInfo) {

		// 리소스 읽어오기
		String resourcePath = resourceInfo.resourcePath();

		String line = Const.EMPTY;
		// TODO utf-8
		try (InputStream is = ResourceFileUtil.class.getResourceAsStream(resourcePath)) {

			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is));

			// TODO 한번에 읽기
			String tempLine;
			while ((tempLine = bufferedReader.readLine()) != null ) {
				line = line.concat(tempLine).concat(System.lineSeparator());
			}

		} catch (IOException e) {
			e.printStackTrace();
		}

		// replace 해서 저장
		Map<String, String> resourceInfoMap = resourceInfo.keyValue();
		try (OutputStream os = resourceInfo.targetPath().write()) {

			String replacedLine = line;
			for (Map.Entry<String, String> arg : resourceInfoMap.entrySet()) {
				replacedLine = replacedLine.replace(arg.getKey(), arg.getValue());
			}

			os.write(replacedLine.getBytes(StandardCharsets.UTF_8));

		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}

	}
	
	private ResourceFileUtil() {}
}
