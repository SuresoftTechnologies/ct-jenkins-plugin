package com.codescroll.plugins.controllertester.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;

import org.junit.Test;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.util.TestConst;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;

public class SelfHealingCommandTest {
	
	/**
	 * getCommand() 에서 셀프 힐링 커맨드를 적절하게 생성해주는지 확인하는 테스트
	 * 셀프 힐링 실행에 필요한 옵션 토큰들, 적절한 공백, 적절한 quotation mark 개수를 체크
	 * @throws Exception 
	 */
	@Test
	public void check_if_self_healing_command_is_generated() throws Exception {
		// dummy 워크스페이스 생성
		FilePath workspace = new FilePath(new File(TestConst.PROJECT_NAME));
		
		// [테스트 대상] 셀프 힐링 실행 커맨드 생성
		SelfHealingCommand selfHealingCommand = new SelfHealingCommand(workspace, TestConst.PROJECT_NAME, TestConst.DUMMY_AUTOCOMMIT_COUNT, true, TestConst.DUMMY_TEST_ENV_KIND);
		String resultCommand = selfHealingCommand.getCommand().toString().replace(TestConst.DOUBLE_DOUBLE_QUOTE, Const.DOUBLE_QUOTE);
		
		// 옵션 토큰, 공백, 따옴표 체크
		assertThat(resultCommand)
				.contains(Const.CMD_PROJECT, Const.CMD_SELF_HEALING, Const.CMD_RETRY_COUNT, Const.CMD_RESULT_PATH, Const.CMD_TEST_ENV_KIND, Const.CMD_AUTO_COMMIT)
				.doesNotContain(TestConst.DOUBLE_DOUBLE_QUOTE);
		assertThat(TestUtils.checkValidQuote(resultCommand))
										.as(TestConst.CHECK_VALID_QUOTE)
										.isTrue();
	}
}
