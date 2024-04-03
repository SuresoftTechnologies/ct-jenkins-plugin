package com.codescroll.plugins.controllertester.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.Locale;

import org.junit.Test;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;

public class IniExecutionCommandTest {
	
	private static final String OPTION_INI_PATH = "ct/ini/sample_cli.ini";
	
	/**<한글>
	 * Windows 환경에서 테스트 실행 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * ini 실행에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_ini_execution_ko_command_is_generated_in_windows() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] ini 실행 커맨드 생성
		IniExecutionCommand iniExecutionCommand = new IniExecutionCommand(workspace, new FilePath(workspace, OPTION_INI_PATH));
		String resultCommand = iniExecutionCommand.getCommand(false).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_INI, Const.CMD_O)
				.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}

	/**<한글 외>
	 * Windows 환경에서 테스트 실행 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * ini 실행에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_ini_execution_en_command_is_generated_in_windows() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] ini 실행 커맨드 생성
		IniExecutionCommand iniExecutionCommand = new IniExecutionCommand(workspace, new FilePath(workspace, OPTION_INI_PATH));
		String resultCommand = iniExecutionCommand.getCommand(false).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_CMD_EXE, Const.CMD_WIN_C, Const.CMD_CSC, Const.CMD_NL,
						Const.CMD_EN_US, Const.CMD_INI, Const.CMD_O)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}
	
	/**<한글>
	 * Linux 환경에서 테스트 실행 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * ini 실행에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_ini_execution_ko_command_is_generated_in_linux() throws Exception {
		
		// 한글 설정
		Locale.setDefault(new Locale(Const.KO));
		System.setProperty(Const.USER_LANGUAGE, Const.KO);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] ini 실행 커맨드 생성
		IniExecutionCommand iniExecutionCommand = new IniExecutionCommand(workspace, new FilePath(workspace, OPTION_INI_PATH));
		String resultCommand = iniExecutionCommand.getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
					.contains(Const.CMD_DOT_CSC, Const.CMD_INI, Const.CMD_O)
					.doesNotContain(Const.CMD_NL, Const.CMD_EN_US, TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}

	/**<한글 외>
	 * Linux 환경에서 테스트 실행 커맨드를 적절하게 생성해주는지 확인하는 테스트,
	 * ini 실행에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_ini_execution_en_command_is_generated_in_linux() throws Exception {
		
		// 영어 설정
		Locale.setDefault(new Locale(Const.EN));
		System.setProperty(Const.USER_LANGUAGE, Const.EN);
		
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] ini 실행 커맨드 생성
		IniExecutionCommand iniExecutionCommand = new IniExecutionCommand(workspace, new FilePath(workspace, OPTION_INI_PATH));
		String resultCommand = iniExecutionCommand.getCommand(true).toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
					.contains(Const.CMD_DOT_CSC, Const.CMD_NL, Const.CMD_EN_US, Const.CMD_INI, Const.CMD_O)
					.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
											.as(TestConst.CHECK_VALID_QUOTE)
											.isTrue();
	}
}
