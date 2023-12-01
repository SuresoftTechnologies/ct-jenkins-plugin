package com.codescroll.plugins.controllertester.util;

public class Const {

	// common
	public static final String EMPTY = "";
	public static final String BLANK = " ";
	public static final String COMMA = ",";
	public static final String SINGLE_QUOTE = "\'";
	public static final String DOUBLE_QUOTE = "\"";
	public static final String SEPARATOR = "/";
	public static final String REV_SEPARATOR = "\\";

	// language
	public static final String USER_LANGUAGE = "user.language";
	public static final String KO = "ko";
	public static final String EN = "en";
	
	// path
	public static final String CT = "ct";
	public static final String GLOBAL = "global";
	public static final String CODESCROLL = "CodeScroll";
	
	public static final String LICENSE = "license";
	
	public static final String ONE_ONE = "1.1";
	public static final String IMPORTED = "imported";
	public static final String TEAM = "team";
	public static final String PROJECTS = "projects";
	public static final String SOURCES = "sources";
	
	public static final String INI = "ini";
	public static final String SAMPLE_CLI_INI = "sample_cli.ini";
	
	public static final String REPORT = "report";
	
	public static final String CTWORKSPACE = "workspace";
	public static final String TEMP = "temp";
	public static final String PROJECT = "project";
	
	public static final String CTMACRO_JSON = "ctmacro.json";
	
	// command
	public static final String CMD_CMD_EXE = "cmd.exe";
	public static final String CMD_CSC_EXE= "csc.exe";
	public static final String CMD_C = "/C";
	public static final String CMD_NL = "-nl";
	public static final String CMD_EN_US = "en_us";
	public static final String CMD_G = "-g";
	public static final String CMD_E = "-e";
	public static final String CMD_W = "-w";
	public static final String CMD_O = "-O";
	public static final String CMD_PROJECT = "-p";
	public static final String CMD_INI = "--ini";
	
	public static final String CMD_IMPORT = "--import";
	public static final String CMD_PATH = "--path";
	public static final String CMD_INCLUDE_SRC = "--include-src";
	public static final String CMD_INCLUDE_TCH = "--include-tch";
	
	public static final String CMD_SYNC_SOURCE = "--sync-source";
	public static final String CMD_ADD_SOURCE = "--add";
	public static final String CMD_DELETE_SOURCE = "--delete";
	
	public static final String CMD_IMPORT_TEAM_PROJECT = "--import-team-project";
	public static final String CMD_PROJECT_NAME = "--project-name";
	public static final String CMD_ADDRESS = "--address";
	public static final String CMD_PORT = "--port";
	public static final String CMD_RUN_WITH_COMMIT = "--run-test-with-commit";
	
	public static final String CMD_SELF_HEALING = "--self-healing";
	public static final String CMD_RETRY_COUNT = "--retry";
	public static final String CMD_AUTO_COMMIT = "--auto-commit";
	public static final String CMD_RESULT_PATH = "--result-path";
	public static final String CMD_TEST_ENV_KIND = "--test-env-kind";
	
	// replace constant
	public static final String CTPATH = "$CTPATH";
	
	public static final String TEAM_ADDRESS = "$TEAM_ADDRESS";
	public static final String TEAM_PORT = "$TEAM_PORT";
	
	public static final String SERVER_IP = "$SERVER_IP";
	public static final String SERVER_OS = "$SERVER_OS";
	public static final String PORT = "$PORT";
	public static final String LICENSE_TYPE = "$LICENSE_TYPE";
	
	public static final String NAME = "$NAME";
	public static final String REMOTE_TARGET = "$REMOTE_TARGET";
	public static final String OUTPUT_DIR = "$OUTPUT_DIR";
	public static final String TEST_ENV_KIND = "$TEST_ENV_KIND";
	public static final String TEST_ENV_KIND_HOST = "1";
	public static final String TEST_ENV_KIND_RTV_OR_TARGET = "2";
	public static final String HTML = "$HTML";
	public static final String PDF = "$PDF";
	
	public static final String ANALYSIS = "$ANALYSIS";
	public static final String RUN_TEST = "$RUN_TEST";
	
	// Json Key
	public static final String RESULT_JSON_PATH = "self-healing/result.json";
	public static final String KEY_SELF_HEALING_TRIAL_LIST = "selfHealingTrialList";
	public static final String KEY_TEST_RESULT = "testResult";
	public static final String KEY_INTEGRATION = "Integration";
	public static final String KEY_UNIT = "Unit";
	public static final String KEY_LOWER_SUCCESS = "success";
	public static final String KEY_UPPER_SUCCESS = "SUCCESS";
	public static final String KEY_NOT_EXECUTED = "NOT_EXECUTED";
	public static final String KEY_ERROR = "ERROR";
	public static final String KEY_FAILURE = "FAILURE";
	public static final String KEY_RESOURCEMAP = "resourceMap";
	public static final String KEY_OLD_FUNCTION_NAME = "oldFunctionName";
	public static final String KEY_NEW_FUNCTION_NAME = "newFunctionName";
	public static final String KEY_FUNCTION = "FUNCTION";
	public static final String KEY_CLASS = "CLASS";
	public static final String KEY_OLD_CLASS_NAME = "oldClassName";
	public static final String KEY_NEW_CLASS_NAME = "newClassName";
	
	private Const() {}
}
