package com.codescroll.plugins.controllertester.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Const {

	// common
	public static final String EMPTY = "";
	public static final String BLANK = " ";
	public static final String COMMA = ",";
	public static final String COMMA_SPACE = ", ";
	public static final String SINGLE_QUOTE = "\'";
	public static final String DOUBLE_QUOTE = "\"";
	public static final String SEPARATOR = "/";
	public static final String REV_SEPARATOR = "\\";
	public static final String RECONFIG_DELIMETER = " → ";
	public static final String SHELL_PREFIX = "#!";
	public static final String NEXT_LINE = System.lineSeparator();

	// language
	public static final String USER_LANGUAGE = "user.language";
	public static final String KO = "ko";
	public static final String EN = "en";
	
	// path
	public static final String CT = "ct";
	public static final String GLOBAL = "global";
	public static final String CODESCROLL = "CodeScroll";
	
	public static final String LICENSE = "license";
	public static final String CT_LIC_PATH = LICENSE + "/ct.lic";
	
	public static final String ONE_ONE = "1.1";
	public static final String IMPORTED = "imported";
	public static final String PARSER_CONFIG = "parserConfig";
	public static final String GLOBAL_DB = "global.db";
	public static final String TEAM = "team";
	public static final String PROJECTS = "projects";
	public static final String SOURCES = "sources";
	
	public static final String INI = "ini";
	public static final String SAMPLE_CLI_INI = "sample_cli.ini";
	
	public static final String REPORT = "report";
	
	public static final String CTWORKSPACE = "workspace";
	public static final String TEMP = "temp";
	
	public static final String CTMACRO_JSON = "ctmacro.json";
	
	// command
	public static final String CMD_CMD_EXE = "cmd.exe";
	public static final String CMD_WIN_C = "/C";
	public static final String CMD_WIN_D = "/D";
	public static final String CMD_BIN_SH = "/bin/sh";
	public static final String CMD_CSC = "csc";
	public static final String CMD_DOT_CSC = "./csc";
	public static final String CMD_CD = "cd";
	public static final String CMD_NL = "-nl";
	public static final String CMD_EN_US = "en_us";
	public static final String CMD_G = "-g";
	public static final String CMD_C = "-c";
	public static final String CMD_E = "-e";
	public static final String CMD_W = "-w";
	public static final String CMD_O = "-O";
	public static final String CMD_PROJECT = "-p";
		
	public static final String CMD_LICENSE = "--license";
	public static final String CMD_IP = "--ip";
	public static final String CMD_PORT = "--port";
	public static final String CMD_NODE_LOCKED = "--node-locked";
	
	public static final String CMD_AI = "--ai";
	public static final String CMD_SERVICE = "--service";
	public static final String CMD_MODEL = "--model";
	public static final String CMD_API_KEY = "--api-key";
	public static final String CMD_BASE_URL = "--base-url";
	public static final String CMD_API_VERSION = "--api-version";
	
	public static final String CMD_INI = "--ini";
	
	public static final String CMD_IMPORT = "--import";
	public static final String CMD_PATH = "--path";
	public static final String CMD_MAPPING_FILE_PATH = "--mapping-file";
	public static final String CMD_INCLUDE_SRC = "--include-src";
	public static final String CMD_INCLUDE_TCH = "--include-tch";
	
	public static final String CMD_SYNC_SOURCE = "--sync-source";
	public static final String CMD_ADD_SOURCE = "--add";
	public static final String CMD_DELETE_SOURCE = "--delete";
	
	public static final String CMD_IMPORT_TEAM_PROJECT = "--import-team-project";
	public static final String CMD_PROJECT_NAME = "--project-name";
	public static final String CMD_ADDRESS = "--address";
	public static final String CMD_RUN_WITH_COMMIT = "--run-test-with-commit";
	
	public static final String CMD_SELF_HEALING = "--self-healing";
	public static final String CMD_RETRY_COUNT = "--retry";
	public static final String CMD_AUTO_COMMIT = "--auto-commit";
	public static final String CMD_RESULT_PATH = "--result-path";
		
	public static final String CMD_CODEBASED_SELF_HEALING = "--codebased-self-healing";
	public static final String CMD_CREATE_CODEBASED_TESTS = "--create-codebased-tests";
	public static final String CMD_ALL_FUNCTIONS = "--all-functions";
	public static final String CMD_UNTESTED_FUNCTIONS = "--untested-functions";
	public static final String CMD_STATEMENT_COVERAGE_GOAL = "--statement-coverage-goal";
	public static final String CMD_MAX_RETRY_COUNT = "--max-retry-count";
	
	public static final String CMD_RESULT_FILE_PATH = "--result-file-path";
	public static final String CMD_EXPORT_TESTS = "--export-tests";
	
	// replace constant
	public static final String CTPATH = "$CTPATH";
	
	public static final String TEAM_ADDRESS = "$TEAM_ADDRESS";
	public static final String TEAM_PORT = "$TEAM_PORT";
	
	public static final String NAME = "$NAME";
	public static final String OUTPUT_DIR = "$OUTPUT_DIR";
	public static final String HTML = "$HTML";
	public static final String PDF = "$PDF";
	
	public static final String SYNCHRONIZE = "$SYNCHRONIZE";
	public static final String ANALYSIS = "$ANALYSIS";
	public static final String CREATE_TEST = "$CREATE_TEST";
	public static final String RUN_TEST = "$RUN_TEST";
	
	// Json Key
	public static final String SELF_HEALING_RESULT_JSON = "self-healing/self-healing_result.json";
	public static final String TEST_RESULT_JSON = "self-healing/test_result.json";
	public static final String KEY_SELF_HEALING_TRIAL_LIST = "selfHealingTrialList";
		
	public static final String AI = "ai";
	public static final String MODELS = "models";
	public static final String AI_RESULT = "ai-result";
	public static final String AI_SELF_HEALING_RESULT_CTSON =  AI_RESULT + "/SelfHealingResults.ctson";	
	public static final String AI_TEST_CREATION_RESULT_CTSON = AI_RESULT + "/TestGenerationResults.ctson";
	public static final String AI_SELF_HEALING_TEST_EXPORT_PATH = AI_RESULT + "/AI-self-healing-code-based-tests";
	public static final String AI_TEST_CREATION_TEST_EXPORT_PATH = AI_RESULT + "/AI-generated-code-based-tests";
	
	public static boolean isWindows() {
		String os = System.getProperty("os.name").toLowerCase();
		return os.contains("win");
	}
	
	/**
	 * @param ctPath
	 * @return 전역 데이터 경로 하위 CodeScroll 경로
	 */
	public static Path getCtGlobalAiModelsPath(String ctPath) {
		if (isWindows()) {
			return Paths.get(System.getenv("CT_RESOURCE_PATH"), CODESCROLL).resolve("1.1").resolve("ai")
					.resolve("models");
		} else {
			return Paths.get(ctPath).getParent().resolve(Const.GLOBAL).resolve(CODESCROLL).resolve("1.1").resolve("ai")
					.resolve("models");
		}
	}

	private Const() {}
}
