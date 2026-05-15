package com.codescroll.plugins.controllertester.ai;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.codescroll.plugins.controllertester.Messages;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.AITestCreationResult;
import com.codescroll.plugins.controllertester.ai.model.SummaryColumn;
import com.codescroll.plugins.controllertester.ai.model.SummaryContent;
import com.codescroll.plugins.controllertester.ai.model.SummaryItem;
import com.codescroll.plugins.controllertester.ai.model.SummaryRow;

import hudson.model.Run;
import jenkins.model.RunAction2;

public class AIResultAction implements RunAction2 {

	private transient Run run;
	private final AITestCreationResult aiTestCreationResult;
	private final AISelfHealingResult aiSelfHealingResult;

	public AIResultAction(AITestCreationResult aiTestCreationResult, AISelfHealingResult aiSelfHealingResult) {
		this.aiTestCreationResult = aiTestCreationResult;
		this.aiSelfHealingResult = aiSelfHealingResult;
	}

	public Run getRun() {
		return run;
	}

	public AITestCreationResult getAiTestCreationResult() {
		return aiTestCreationResult;
	}

	public AISelfHealingResult getAiSelfHealingResult() {
		return aiSelfHealingResult;
	}

	@Override
	public String getIconFileName() {
		if (aiTestCreationResult != null || aiSelfHealingResult != null) {
			return "/plugin/ct-jenkins-plugin/icons/jenkins_ai_result_summary.png";
		}
		return null;
	}

	@Override
	public String getDisplayName() {
		return Messages.AIResultAction_DisplayName();
	}

	@Override
	public String getUrlName() {
		if (aiTestCreationResult != null || aiSelfHealingResult != null) {
			return "ai-result";
		}
		return null;
	}

	@Override
	public void onAttached(Run<?, ?> run) {
		this.run = run;
	}

	@Override
	public void onLoad(Run<?, ?> run) {
		this.run = run;
	}

	/* ===== jelly 노출용 ===== */

	public List<SummaryItem> getCreationSummaryItems() {
		return summaryOf(aiTestCreationResult != null ? aiTestCreationResult.getSummaryContents() : null);
	}

	public List<SummaryItem> getCreationCoverageItems() {
		return coverageOf(aiTestCreationResult != null ? aiTestCreationResult.getSummaryContents() : null);
	}

	public List<SummaryItem> getSelfHealingSummaryItems() {
		return summaryOf(aiSelfHealingResult != null ? aiSelfHealingResult.getSummaryContents() : null);
	}

	public List<SummaryItem> getSelfHealingCoverageItems() {
		return coverageOf(aiSelfHealingResult != null ? aiSelfHealingResult.getSummaryContents() : null);
	}

	/**
	 * 해당 item의 rows에 실제로 존재하는 SummaryColumn을 enum 선언 순서대로 반환.
	 * Jenkins UI에서는 워크스페이스 파일을 직접 열 수 없으므로 FILE 컬럼은 파일명 텍스트만 표시한다(링크 없음).
	 */
	public List<SummaryColumn> getColumnsFor(SummaryItem item) {
		return collectColumns(item, EnumSet.noneOf(SummaryColumn.class));
	}

	/**
	 * Self-healing 표에서는 MODIFIED_CBT_FILE 컬럼과 동일한 파일명이 중복되므로 FILE 컬럼을 제외한다.
	 */
	public List<SummaryColumn> getSelfHealingColumnsFor(SummaryItem item) {
		return collectColumns(item, EnumSet.of(SummaryColumn.FILE));
	}

	private List<SummaryColumn> collectColumns(SummaryItem item, Set<SummaryColumn> excluded) {
		if (item == null || item.getRows().isEmpty()) {
			return List.of();
		}

		Set<SummaryColumn> present = EnumSet.noneOf(SummaryColumn.class);
		for (SummaryRow row : item.getRows()) {
			present.addAll(row.getValues().keySet());
		}

		List<SummaryColumn> ordered = new ArrayList<>();
		for (SummaryColumn column : SummaryColumn.values()) {
			if (present.contains(column) && !excluded.contains(column)) {
				ordered.add(column);
			}
		}
		return ordered;
	}

	public String getColumnTitle(SummaryColumn column) {
		if (column == null) {
			return "";
		}
		switch (column) {
			case REQUIREMENT:
				return Messages.SummaryColumn_Requirement();
			case FUNCTION:
				return Messages.SummaryColumn_Function();
			case MODIFIED_CBT_FILE:
				return Messages.SummaryColumn_ModifiedCBTFile();
			case TRACEABILITY:
				return Messages.SummaryColumn_Traceability();
			case COVERAGE:
				return Messages.SummaryColumn_Coverage();
			case FILE:
				return Messages.SummaryColumn_File();
			default:
				return column.name();
		}
	}

	public String getCellValue(SummaryRow row, SummaryColumn column) {
		if (row == null || column == null) {
			return "";
		}
		String value = row.get(column);
		return value != null ? value : "";
	}

	public boolean hasRows(SummaryItem item) {
		return item != null && !item.getRows().isEmpty();
	}

	/* ===== 내부 헬퍼 ===== */

	private static List<SummaryItem> summaryOf(SummaryContent content) {
		return content != null ? content.getSummary() : List.of();
	}

	private static List<SummaryItem> coverageOf(SummaryContent content) {
		return content != null ? content.getStatementCoverage() : List.of();
	}
}
