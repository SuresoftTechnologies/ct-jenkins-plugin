package com.codescroll.plugins.controllertester.ai.model;

public class SummaryItem {
	private SummaryKey key;
    private String value;
    private SourceContent sourceContent;  // nullable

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

    public SourceContent getSourceContent() {
        return sourceContent;
    }

    public void setSourceContent(SourceContent sourceContent) {
        this.sourceContent = sourceContent;
    }
}
