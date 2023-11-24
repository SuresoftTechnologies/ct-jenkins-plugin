package com.codescroll.plugins.controllertester.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;

import org.apache.commons.io.FileUtils;
import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.EnvVars;
import hudson.FilePath;
import hudson.model.FreeStyleProject;

public class ResourceFileUtilTest {
	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	
	private static final String ORACLE_LICENSE_PATH = "/ResourceFileUtilTest/oracle_csut_lic.properties";
	private static final String ORACLE_INI_PATH = "/ResourceFileUtilTest/oracle_sample_cli.ini";
	private static final String CSUT_LIC_PROPERTIES = "csut_lic.properties";
	
	private static final String INI_TEMPLATE_PATH = "ct/ini/sample_cli.ini";
	private static final String FLOATING_LICENSE_PATH = "ct/global/CodeScroll/license";
	
	/**
	 * 워크스페이스 내부에 리소스 ini 파일을 적절하게 작성 후 지정된 경로에 잘 복사해주는지 확인하는 테스트
	 * 리소스 경로를 테스트 대상 메소드에 적용한 뒤 워크스페이스에 복사된 파일과 오라클 파일을 비교, 내용이 동일한지 테스트
	 * @throws Exception 
	 * project name : test
	 * analysis : true
	 * execute test : true
	 * RTV : true
	 * output dir : 
	 * test env kind : 2
	 * html : true
	 * pdf : true
	 */
	@Test
	public void check_if_ini_file_is_copied_to_workspace() throws Exception {
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		// 환경변수 준비
		EnvVars projectEnv = project.getCharacteristicEnvVars();
		projectEnv.put(Const.REMOTE_TARGET, String.valueOf(true));
		projectEnv.put(Const.OUTPUT_DIR, Const.EMPTY);
		projectEnv.put(Const.TEST_ENV_KIND, Const.TEST_ENV_KIND_RTV_OR_TARGET);
		projectEnv.put(Const.HTML, String.valueOf(true));
		projectEnv.put(Const.PDF, String.valueOf(true));
		
		// [테스트 대상] ini 파일 작성
		ResourceFileUtil.writeIniInfo(new FilePath(workspace, INI_TEMPLATE_PATH), projectEnv, TestConst.PROJECT_NAME, true, true);
		
		// oracle과 내용이 동일한지 확인
		File oracleFile = new File(getClass().getResource(ORACLE_INI_PATH).getFile());
		File resultFile = new File(new FilePath(workspace, INI_TEMPLATE_PATH).getRemote());
		assertThat(FileUtils.contentEquals(oracleFile, resultFile)).isTrue();
		
	}
	
	/**
	 * 워크스페이스 내부에 라이선스 파일을 적절하게 작성 후 지정된 경로에 잘 복사해주는지 확인하는 테스트
	 * 리소스 경로를 테스트 대상 메소드에 적용한 뒤 워크스페이스에 복사된 파일과 오라클 파일을 비교, 내용이 동일한지 테스트
	 * @throws Exception 
	 * SERVER_IP=1.1.1.1
	 * SERVER_OS=0
	 * PORT=13000
	 * LICENSE_TYPE=0
	 */
	@Test
	public void check_if_license_file_is_copied_to_workspace() throws Exception {
		
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		// 환경변수 준비
		EnvVars envVars = new EnvVars(Const.SERVER_IP, TestConst.DUMMY_SERVER_IP, Const.SERVER_OS, TestConst.DUMMY_LICENSE_TYPE,
				Const.PORT, TestConst.DUMMY_SERVER_PORT, Const.LICENSE_TYPE, TestConst.DUMMY_LICENSE_TYPE);
		
		// [테스트 대상] 라이선스 파일 작성
		ResourceFileUtil.writeLicenseInfo(new FilePath(workspace, FLOATING_LICENSE_PATH), envVars);
		
		// oracle과 내용이 동일한지 확인
		File oracleFile = new File(getClass().getResource(ORACLE_LICENSE_PATH).getFile());
		String licenseFilePath = String.join(Const.SEPARATOR, new FilePath(workspace, FLOATING_LICENSE_PATH).getRemote(), CSUT_LIC_PROPERTIES);
		File resultFile = new File(licenseFilePath);
		assertThat(FileUtils.contentEquals(oracleFile, resultFile)).isTrue();
	}
}
