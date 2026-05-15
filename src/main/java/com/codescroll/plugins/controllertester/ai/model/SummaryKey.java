package com.codescroll.plugins.controllertester.ai.model;

import com.codescroll.plugins.controllertester.Messages;

/**
 * ct-maven 측 SummaryKey 와 동일한 enum 값을 보유한다.
 * Gson 역직렬화에서 누락된 값이 있으면 실패하므로 모두 정의해 둔다.
 */
public enum SummaryKey {

	SUMMARY {
		@Override public String getTitle() { return Messages.SummaryKey_Summary(); }
	},
	STATEMENT_COVERAGE {
		@Override public String getTitle() { return Messages.SummaryKey_StatementCoverage(); }
	},
	COMPILE_SUCCESS {
		@Override public String getTitle() { return Messages.SummaryKey_CompileSuccess(); }
	},
	COMPILE_ERROR {
		@Override public String getTitle() { return Messages.SummaryKey_CompileError(); }
	},
	GENERATION_SUCCESS {
		@Override public String getTitle() { return Messages.SummaryKey_GenerationSuccess(); }
	},
	GENERATION_FAILED {
		@Override public String getTitle() { return Messages.SummaryKey_GenerationFailed(); }
	},
	SKIPPED {
		@Override public String getTitle() { return Messages.SummaryKey_Skipped(); }
	},
	INIT_COVERAGE {
		@Override public String getTitle() { return Messages.SummaryKey_InitialCoverage(); }
	},
	FINAL_COVERAGE {
		@Override public String getTitle() { return Messages.SummaryKey_FinalCoverage(); }
	},
	TRACEABILITY {
		@Override public String getTitle() { return Messages.SummaryKey_Traceability(); }
	};

	public abstract String getTitle();
}
