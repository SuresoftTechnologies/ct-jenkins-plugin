package com.codescroll.plugins.controllertester.model;

import java.io.IOException;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public class TestResultTypeAdapter extends TypeAdapter<TestResultType> {

	@Override
	public void write(JsonWriter out, TestResultType value) throws IOException {
		out.value(value.name());
	}

	@Override
	public TestResultType read(JsonReader in) throws IOException {
		return TestResultType.valueOf(in.nextString());
	}

}
