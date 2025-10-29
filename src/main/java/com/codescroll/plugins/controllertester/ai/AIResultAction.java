package com.codescroll.plugins.controllertester.ai;

import java.util.List;
import java.util.stream.Collectors;

import com.codescroll.plugins.controllertester.Messages;
import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.AITestCreationResult;
import com.codescroll.plugins.controllertester.ai.model.SummaryItem;
import com.codescroll.plugins.controllertester.ai.model.SummaryKey;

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
	
	public List<String> getAISettingSummary() {
		return aiTestCreationResult.getSummaryContents().getSettings()
				.stream()
				.map(setting -> setting.getKey().getTitle() + ": " + setting.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getAICreationResultSummary() {
		return aiTestCreationResult.getSummaryContents().getSummary()
				.stream()
				.map(summary -> summary.getKey().getTitle() + ": " + summary.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getAICreationCoverageSummary() {
		return aiTestCreationResult.getSummaryContents().getTotalCoverage()
				.stream()
				.map(coverage -> coverage.getKey().getTitle() + ": " + coverage.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getSuccessfulCodeBasedCreationTests() {
		return getCodeBasedCreationTests(SummaryKey.SUCCESS);
	}
	
	public List<String> getFailedCodeBasedCreationTests() {
		return getCodeBasedCreationTests(SummaryKey.FAILURE);
	}
	
	public List<String> getCompileErrorCodeBasedCreationTests() {
		return getCodeBasedCreationTests(SummaryKey.COMPILE_ERROR);
	}
	
	private List<String> getCodeBasedCreationTests(SummaryKey summaryKey) {
		SummaryItem summaryItem = aiTestCreationResult.getSummaryContents().getSummary().stream()
				.filter(summary -> summary.getKey().equals(summaryKey))
				.findFirst()
				.orElse(null);

		if (summaryItem != null) {
			return summaryItem.getSourceContent().getLinks()
					.stream()
					.map(link -> link.getSource())
					.collect(Collectors.toList());
		}
		return List.of();
	}
	
	public List<String> getAISelfHealingResultSummary() {
		return aiSelfHealingResult.getSummaryContents().getSummary()
				.stream()
				.map(summary -> summary.getKey().getTitle() + ": " + summary.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getSuccessfulCodeBasedSelfHealingTests() {
		return getCodeBasedSelfHealingTests(SummaryKey.SUCCESS);
	}
	
	public List<String> getFailedCodeBasedSelfHealingTests() {
		return getCodeBasedSelfHealingTests(SummaryKey.FAILURE);
	}
	
	private List<String> getCodeBasedSelfHealingTests(SummaryKey summaryKey) {
		SummaryItem summaryItem = aiSelfHealingResult.getSummaryContents().getSummary().stream()
				.filter(summary -> summary.getKey().equals(summaryKey))
				.findFirst()
				.orElse(null);

		if (summaryItem != null) {
			return summaryItem.getSourceContent().getLinks()
					.stream()
					.map(link -> link.getSource())
					.collect(Collectors.toList());
		}
		return List.of();
	}
}
