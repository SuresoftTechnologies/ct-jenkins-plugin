package com.codescroll.plugins.controllertester;

import java.util.LinkedHashMap;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.JsonUtil;

import hudson.FilePath;

public class SelfHealingResult {
	
	private boolean successExist = false;
	
	private Long integrationSuccess;
	private Long integrationNotExecuted;
	private Long integrationError;
	private Long integrationFailure;
	
	private Long unitSuccess;
	private Long unitNotExecuted;
	private Long unitError;
	private Long unitFailure;
	
	private Map<String, String> functionMap;
	private Map<String, String> classMap;
	
	public SelfHealingResult(FilePath workspace) {
		loadResultJson(workspace);
	}
	
	public Long getIntegrationSuccess() { return integrationSuccess; }
	public Long getIntegrationNotExecuted() { return integrationNotExecuted; }
	public Long getIntegrationError() { return integrationError; }
	public Long getIntegrationFailure() { return integrationFailure; }
	public Long getUnitSuccess() { return unitSuccess; }
	public Long getUnitNotExecuted() { return unitNotExecuted;	}
	public Long getUnitError() { return unitError; }
	public Long getUnitFailure() { return unitFailure; }
	public Map<String, String> getFunctionMap() { return functionMap; }
	public Map<String, String> getClassMap() { return classMap; }
	
	public boolean successfulResultExist() {
		return successExist;
	}

	private void loadResultJson(FilePath workspace) {
		
		FilePath jsonFilePath = new FilePath(workspace, Const.RESULT_JSON_PATH);
		JSONObject json = JsonUtil.readJsonObject(jsonFilePath);
		
		JSONArray selfHealingTrialArray = (JSONArray) json.get(Const.KEY_SELF_HEALING_TRIAL_LIST);
		
		if (selfHealingTrialArray != null) {			
			JSONObject lastObject = (JSONObject) selfHealingTrialArray.get(selfHealingTrialArray.size() - 1);
			boolean isSuccess = (Boolean) lastObject.get(Const.KEY_LOWER_SUCCESS);
			
			JSONObject resultObject = isSuccess ? lastObject : JsonUtil.getMostSuccessfulResult(selfHealingTrialArray);
			saveResult(resultObject);
			successExist = true;
		}
	}
	
	@SuppressWarnings("unchecked")
	private void saveResult(JSONObject lastObject) {
		
		JSONObject testResult = (JSONObject) lastObject.get(Const.KEY_TEST_RESULT);
		
		JSONObject integration = (JSONObject) testResult.get(Const.KEY_INTEGRATION);
		this.integrationSuccess = (Long) integration.get(Const.KEY_UPPER_SUCCESS);
		this.integrationNotExecuted = (Long) integration.get(Const.KEY_NOT_EXECUTED);
		this.integrationError = (Long) integration.get(Const.KEY_ERROR);
		this.integrationFailure = (Long) integration.get(Const.KEY_FAILURE);
		
		JSONObject unit = (JSONObject) testResult.get(Const.KEY_UNIT);
		this.unitSuccess = (Long) unit.get(Const.KEY_UPPER_SUCCESS);
		this.unitNotExecuted = (Long) unit.get(Const.KEY_NOT_EXECUTED);
		this.unitError = (Long) unit.get(Const.KEY_ERROR);
		this.unitFailure = (Long) unit.get(Const.KEY_FAILURE);
		
		JSONObject resourceMap = (JSONObject) lastObject.get(Const.KEY_RESOURCEMAP);
		
		this.functionMap = new LinkedHashMap<>();				
		JSONArray reconfigedFunction = (JSONArray) resourceMap.get(Const.KEY_FUNCTION);
		if (reconfigedFunction != null) {
			reconfigedFunction.forEach(f -> {
				JSONObject funcObject = (JSONObject) f;
				functionMap.put((String) funcObject.get(Const.KEY_OLD_FUNCTION_NAME), (String) funcObject.get(Const.KEY_NEW_FUNCTION_NAME));
			});
		}
		
		this.classMap = new LinkedHashMap<>();	
		JSONArray reconfigedClass = (JSONArray) resourceMap.get(Const.KEY_CLASS);
		if (reconfigedClass != null) {
			reconfigedClass.forEach(c -> {
				JSONObject classObject = (JSONObject) c;
				classMap.put((String) classObject.get(Const.KEY_OLD_CLASS_NAME), (String) classObject.get(Const.KEY_NEW_CLASS_NAME));
			});
		}
		
	}
	
}
