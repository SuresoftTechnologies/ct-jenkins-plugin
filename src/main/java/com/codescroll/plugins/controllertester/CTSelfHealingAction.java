package com.codescroll.plugins.controllertester;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.codescroll.plugins.controllertester.ai.model.AISelfHealingResult;
import com.codescroll.plugins.controllertester.ai.model.SummaryItem;
import com.codescroll.plugins.controllertester.ai.model.SummaryKey;
import com.codescroll.plugins.controllertester.model.ResourceMap.FaultInjectionResource;
import com.codescroll.plugins.controllertester.model.ResourceMap.GlobalVariableResource;
import com.codescroll.plugins.controllertester.model.ResourceMap.TestResource;
import com.codescroll.plugins.controllertester.model.SelfHealingResult;
import com.codescroll.plugins.controllertester.model.TestResult;
import com.codescroll.plugins.controllertester.model.TestResultType;
import com.codescroll.plugins.controllertester.model.TestResultTypeAdapter;
import com.codescroll.plugins.controllertester.util.Const;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import hudson.FilePath;
import hudson.model.Run;
import jenkins.model.RunAction2;

public class CTSelfHealingAction implements RunAction2 {

	private transient Run run;
	private final SelfHealingResult selfHealingResult;
	private final TestResult testResult;
	private final AISelfHealingResult aiSelfHealingResult;
	
	public CTSelfHealingAction(FilePath workspace) {
		this.selfHealingResult = getMostSuccessfulSelfHealingResult(workspace);
		this.testResult = getTestResult(workspace);
		this.aiSelfHealingResult = getAISelfHealingResult(workspace);
	}

	public Run getRun() { 
		return run; 
	}
	
	public SelfHealingResult getSelfHealingResult() { 
		return selfHealingResult; 
	}
	
	public TestResult getTestResult() {
		return testResult;
	}
	
	public AISelfHealingResult getAiSelfHealingResult() {
		return aiSelfHealingResult;
	}
	
	@Override
	public String getIconFileName() {
		if (selfHealingResult != null || aiSelfHealingResult != null) {			
			return "/plugin/ct-jenkins-plugin/icons/jenkins_self_healing_summary.png";
		}
		return null;
	}

	@Override
	public String getDisplayName() {
		return Messages.CTSelfHealingAction_DisplayName();
	}

	@Override
	public String getUrlName() {
		if (selfHealingResult != null || aiSelfHealingResult != null) {
			return "self-healing";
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
	
	private SelfHealingResult getMostSuccessfulSelfHealingResult(FilePath workspace) {
		FilePath jsonFilePath = new FilePath(workspace, Const.SELF_HEALING_RESULT_JSON);
		try {
			if (!jsonFilePath.exists()) {
				return null;
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
		
		SelfHealingResult maxSuccessTrial = null;
		int maxSuccessValue = Integer.MIN_VALUE;
		Gson gson = new GsonBuilder().registerTypeAdapter(TestResultType.class, new TestResultTypeAdapter()).create();
		
		try (Reader reader = new InputStreamReader(jsonFilePath.read())) {
			Iterator<JsonElement> iterator = JsonParser.parseReader(reader).getAsJsonArray().iterator();
            
            while (iterator.hasNext()) {
            	JsonObject trialObject = iterator.next().getAsJsonObject();
            	
            	SelfHealingResult trialResult = gson.fromJson(trialObject, SelfHealingResult.class);
            	if (trialResult.isSuccess()) {
            		return trialResult;
            	}
            	
            	int successValue = trialResult.getTestResult().getUnit().get(TestResultType.SUCCESS) 
            			+ trialResult.getTestResult().getIntegration().get(TestResultType.SUCCESS);
            	
            	if (successValue > maxSuccessValue) {
            		maxSuccessValue = successValue;
            		maxSuccessTrial = trialResult;
            	}
            }
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
		
		return maxSuccessTrial;
	}
	
	private TestResult getTestResult(FilePath workspace) {
		FilePath resultJson = new FilePath(workspace, Const.TEST_RESULT_JSON);
		try {
			if (resultJson.exists()) {			
				Gson gson = new GsonBuilder().registerTypeAdapter(TestResultType.class, new TestResultTypeAdapter()).create();
				
				try (Reader reader = new InputStreamReader(resultJson.read())) {
					return gson.fromJson(reader, TestResult.class);
				}
			}
		} catch (JsonSyntaxException | JsonIOException | IOException | InterruptedException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private AISelfHealingResult getAISelfHealingResult(FilePath workspace) {
		FilePath resultJson = new FilePath(workspace, Const.AI_SELF_HEALING_RESULT_CTSON);
		
		try {
			if (!resultJson.exists()) {
				return null;
			}
			try (Reader reader = new InputStreamReader(resultJson.read())) {
				return new Gson().fromJson(reader, AISelfHealingResult.class);
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
		
		return null;
	}
	
	public String getUnitTestResultOf(String resultType) {
		TestResultType type = TestResultType.valueOf(resultType);
		Integer testResultValue = testResult.getUnit().get(type);
		Integer selfHealingResultValue = selfHealingResult.getTestResult().getUnit().get(type);
		
		return getResultString(testResultValue, selfHealingResultValue);
	}
	
	public String getIntegrationTestResultOf(String resultType) {
		TestResultType type = TestResultType.valueOf(resultType);
		Integer testResultValue = testResult.getIntegration().get(type);
		Integer selfHealingResultValue = selfHealingResult.getTestResult().getIntegration().get(type);
		
		return getResultString(testResultValue, selfHealingResultValue);
	}
	
	private String getResultString(Integer testResultValue, Integer selfHealingResultValue) {
		// 변화가 없는 경우 값만 출력
		if (Objects.equals(testResultValue, selfHealingResultValue)) {
			return testResultValue.toString();
		}
		
		return String.join(Const.RECONFIG_DELIMETER, testResultValue.toString(), selfHealingResultValue.toString());
	}
	
	public boolean hasReconfigRquiredResource() {
		return !selfHealingResult.getResourceMap().getGlobal().isEmpty()
				|| !selfHealingResult.getResourceMap().getFaultInjection().isEmpty()
				|| !selfHealingResult.getResourceMap().getTest().isEmpty();
	}
	
	public String getGlobalVariables() {
		return selfHealingResult.getResourceMap().getGlobal()
			.stream()
			.map(GlobalVariableResource::getVariable)
			.collect(Collectors.joining(Const.COMMA_SPACE));
	}
	
	public String getFaultInjections() {
		return selfHealingResult.getResourceMap().getFaultInjection()
			.stream()
			.map(FaultInjectionResource::getFunction)
			.collect(Collectors.joining(Const.COMMA_SPACE));
	}
	
	public String getTests() {
		return selfHealingResult.getResourceMap().getTest()
			.stream()
			.map(TestResource::getTestName)
			.collect(Collectors.joining(Const.COMMA_SPACE));
	}
	
	public List<String> getAIResultSummary() {
		return aiSelfHealingResult.getSummaryContents().getSummary()
				.stream()
				.map(summary -> summary.getKey().getTitle() + ": " + summary.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getAICoverageSummary() {
		return aiSelfHealingResult.getSummaryContents().getTotalCoverage()
				.stream()
				.map(coverage -> coverage.getKey().getTitle() + ": " + coverage.getValue())
				.collect(Collectors.toList());
	}
	
	public List<String> getSuccessfulCodeBasedTests() {
		return getCodeBasedTests(SummaryKey.SUCCESS);
	}
	
	public List<String> getFailedCodeBasedTests() {
		return getCodeBasedTests(SummaryKey.FAILURE);
	}
	
	public List<String> getCompileErrorCodeBasedTests() {
		return getCodeBasedTests(SummaryKey.COMPILE_ERROR);
	}
	
	private List<String> getCodeBasedTests(SummaryKey summaryKey) {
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
