package com.codescroll.plugins.controllertester.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import hudson.FilePath;

public class JsonUtil {
	
	public static JSONObject readJsonObject(FilePath jsonPath) {
		
		// json parser
		JSONParser parser = new JSONParser();
		
		try (InputStream reader = jsonPath.read()){
			Reader fileReader = new InputStreamReader(reader, StandardCharsets.UTF_8);
			return (JSONObject) parser.parse(fileReader);
		} catch (IOException | ParseException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
		return new JSONObject();
		
	}
	
	public static JSONObject getMostSuccessfulResult(JSONArray jsonArray) {
		
		JSONObject result = new JSONObject();
		Long successIntegrationCount = 0L;
		Long successUnitCount = 0L;
		
		for (Object item : jsonArray) {
			
			JSONObject itemObject = (JSONObject) item;
			JSONObject testResult = (JSONObject) itemObject.get(Const.KEY_TEST_RESULT);
			JSONObject integration = (JSONObject) testResult.get(Const.KEY_INTEGRATION);
			JSONObject unit = (JSONObject) testResult.get(Const.KEY_UNIT);
			
			Long integrationSuccess = (Long) integration.get(Const.KEY_UPPER_SUCCESS);
			Long unitSuccess = (Long) unit.get(Const.KEY_UPPER_SUCCESS);
			
			// 단위 테스트와 통합 테스트 개수가 기존 최댓값보다 같거나 큰 경우 && 단위 테스트와 통합 테스트 개수 합이 기존 최댓값보다 큰 경우
			// -> 최댓값 업데이트
			if ((successUnitCount <= unitSuccess || successIntegrationCount <= integrationSuccess)
					&& (successIntegrationCount + successUnitCount <= integrationSuccess + unitSuccess)) {
				successIntegrationCount = integrationSuccess;
				successUnitCount = unitSuccess;
				
				result = itemObject;
			}
			
		}
		return result;
		
	}
	
	private JsonUtil() { }
}
