package com.codescroll.plugins.controllertester.ai.model;

import java.util.Collections;
import java.util.List;

public class SummaryItem {
	private SummaryKey key;
	private String value;
	private List<SummaryRow> rows;

	public SummaryKey getKey() {
		return key;
	}

	public void setKey(SummaryKey key) {
		this.key = key;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public List<SummaryRow> getRows() {
		return rows != null ? rows : Collections.emptyList();
	}

	public void setRows(List<SummaryRow> rows) {
		this.rows = rows;
	}
}
