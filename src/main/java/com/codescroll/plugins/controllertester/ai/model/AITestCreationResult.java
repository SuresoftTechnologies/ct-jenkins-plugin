package com.codescroll.plugins.controllertester.ai.model;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.codescroll.plugins.controllertester.ai.AIResult;

public class AITestCreationResult implements AIResult {
	private SummaryContent summaryContents;

	public SummaryContent getSummaryContents() {
		return summaryContents;
	}

	public void setSummaryContents(SummaryContent summaryContents) {
		this.summaryContents = summaryContents;
	}

	@Override
	public List<String> getAllResultFileNames() {
		if (summaryContents == null) {
			return List.of();
		}
		return Stream.of(summaryContents.getSummary(), summaryContents.getStatementCoverage())
				.flatMap(List::stream)
				.flatMap(item -> item.getRows().stream())
				.map(row -> row.get(SummaryColumn.FILE))
				.filter(name -> name != null && !name.isBlank())
				.collect(Collectors.toList());
	}
}
