package com.codescroll.plugins.controllertester.testresult.model;

import java.util.List;

import com.codescroll.plugins.controllertester.testresult.TestDataPublisher;

public interface CTTask {
    String getTestResults();
    List<TestDataPublisher> getTestDataPublishers();
}
