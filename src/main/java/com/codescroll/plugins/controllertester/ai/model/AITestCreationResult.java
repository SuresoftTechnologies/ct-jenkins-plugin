package com.codescroll.plugins.controllertester.ai.model;

import java.util.List;
import java.util.stream.Collectors;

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
		return summaryContents.getSummary().stream()
				.flatMap(summaryItem -> summaryItem.getSourceContent().getLinks().stream())
				.map(Link::getSource)
				.collect(Collectors.toList());
	}
}
