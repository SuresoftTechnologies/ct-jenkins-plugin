package com.codescroll.plugins.controllertester.ai.model;

public class CoverageItem {
	private CoverageKey key;
    private String value;

    public CoverageKey getKey() {
        return key;
    }

    public void setKey(CoverageKey key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
