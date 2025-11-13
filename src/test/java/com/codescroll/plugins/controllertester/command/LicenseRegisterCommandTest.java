package com.codescroll.plugins.controllertester.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.Locale;

import org.junit.Test;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;

public class LicenseRegisterCommandTest {
	
	/**<한글>
	 * Windows 환경에서 라이선스 등록 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * 라이선스 등록에 필요한 커맨드 토큰, quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_license_register_ko_command_is_generated_in_windows() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] 노드락 라이선스 등록 커맨드 생성
		LicenseRegisterCommand nodelockedRegisterCommand = new LicenseRegisterCommand(workspace,
				new File(TestConst.DUMMY_LICENSE_FILE));
		String nodelockedResult = nodelockedRegisterCommand.getCommand(false).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);

		// [테스트 대상] 플로팅 라이선스 등록 커맨드 생성
		LicenseRegisterCommand floatingRegisterCommand = new LicenseRegisterCommand(workspace,
				TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		String floatingResult = floatingRegisterCommand.getCommand(false).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(nodelockedResult)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_C, Const.CMD_LICENSE, Const.CMD_O, Const.CMD_LIC_PATH)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_IP, Const.CMD_PORT);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
		assertThat(floatingResult)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_C, Const.CMD_LICENSE,
						Const.CMD_O, Const.CMD_IP, Const.CMD_PORT)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_LIC_PATH);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}

	/**<한글 외>
	 * Windows 환경에서 라이선스 등록 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * 라이선스 등록에 필요한 커맨드 토큰, quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_license_register_en_command_is_generated_in_windows() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] 노드락 라이선스 등록 커맨드 생성
		LicenseRegisterCommand nodelockedRegisterCommand = new LicenseRegisterCommand(workspace,
				new File(TestConst.DUMMY_LICENSE_FILE));
		String nodelockedResult = nodelockedRegisterCommand.getCommand(false).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);

		// [테스트 대상] 플로팅 라이선스 등록 커맨드 생성
		LicenseRegisterCommand floatingRegisterCommand = new LicenseRegisterCommand(workspace,
				TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		String floatingResult = floatingRegisterCommand.getCommand(false).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(nodelockedResult)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_C,
						Const.CMD_LICENSE, Const.CMD_O, Const.CMD_LIC_PATH)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_IP, Const.CMD_PORT);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
		assertThat(floatingResult)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_C,
						Const.CMD_LICENSE, Const.CMD_O, Const.CMD_IP, Const.CMD_PORT)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_LIC_PATH);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}
	
	/**<한글>
	 * Linux 환경에서 라이선스 등록 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * 라이선스 등록에 필요한 커맨드 토큰, quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_license_register_ko_command_is_generated_in_linux() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] 노드락 라이선스 등록 커맨드 생성
		LicenseRegisterCommand nodelockedRegisterCommand = new LicenseRegisterCommand(workspace,
				new File(TestConst.DUMMY_LICENSE_FILE));
		String nodelockedResult = nodelockedRegisterCommand.getCommand(true).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);

		// [테스트 대상] 플로팅 라이선스 등록 커맨드 생성
		LicenseRegisterCommand floatingRegisterCommand = new LicenseRegisterCommand(workspace,
				TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		String floatingResult = floatingRegisterCommand.getCommand(true).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(nodelockedResult)
				.contains(Const.CMD_DOT_CSC, Const.CMD_C, Const.CMD_LICENSE, Const.CMD_O, Const.CMD_LIC_PATH)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_IP, Const.CMD_PORT);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
		assertThat(floatingResult)
				.contains(Const.CMD_DOT_CSC, Const.CMD_C, Const.CMD_LICENSE,
						Const.CMD_O, Const.CMD_IP, Const.CMD_PORT)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_LIC_PATH);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}

	/**<한글 외>
	 * Linux 환경에서 라이선스 등록 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * 라이선스 등록에 필요한 커맨드 토큰, quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_license_register_en_command_is_generated_in_linux() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] 노드락 라이선스 등록 커맨드 생성
		LicenseRegisterCommand nodelockedRegisterCommand = new LicenseRegisterCommand(workspace,
				new File(TestConst.DUMMY_LICENSE_FILE));
		String nodelockedResult = nodelockedRegisterCommand.getCommand(true).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);

		// [테스트 대상] 플로팅 라이선스 등록 커맨드 생성
		LicenseRegisterCommand floatingRegisterCommand = new LicenseRegisterCommand(workspace,
				TestConst.DUMMY_SERVER_IP, TestConst.DUMMY_SERVER_PORT);
		String floatingResult = floatingRegisterCommand.getCommand(true).toString()
				.replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(nodelockedResult)
				.contains(Const.CMD_DOT_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_C, Const.CMD_LICENSE, Const.CMD_O,
						Const.CMD_LIC_PATH)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_IP, Const.CMD_PORT);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
		assertThat(floatingResult)
				.contains(Const.CMD_DOT_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_C, Const.CMD_LICENSE, Const.CMD_O,
						Const.CMD_IP, Const.CMD_PORT)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE, Const.CMD_LIC_PATH);
		assertThat(TestUtils.checkValidQuote(nodelockedResult))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}
	
}
