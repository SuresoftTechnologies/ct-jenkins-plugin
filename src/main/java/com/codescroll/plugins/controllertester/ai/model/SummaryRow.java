package com.codescroll.plugins.controllertester.ai.model;

import java.util.Collections;
import java.util.Map;

public class SummaryRow {

	private Map<SummaryColumn, String> values;

	public Map<SummaryColumn, String> getValues() {
		return values != null ? values : Collections.emptyMap();
	}

	public void setValues(Map<SummaryColumn, String> values) {
		this.values = values;
	}

	public String get(SummaryColumn column) {
		return getValues().get(column);
	}
}
