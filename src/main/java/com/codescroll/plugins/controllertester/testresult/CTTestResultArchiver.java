/*
v * The MIT License
 *
 * Copyright (c) 2004-2009, Sun Microsystems, Inc., Kohsuke Kawaguchi, Martin Eigenbrodt,
 * Tom Huybrechts, Yahoo!, Inc., Richard Hierlmeier
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package com.codescroll.plugins.controllertester.testresult;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import org.apache.tools.ant.types.FileSet;
import org.jenkinsci.Symbol;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.DataBoundSetter;

import com.codescroll.plugins.controllertester.testresult.CTTestResultAction.Data;
import com.codescroll.plugins.controllertester.testresult.model.CTTestResult;
import com.codescroll.plugins.controllertester.testresult.model.CTTask;
import com.codescroll.plugins.controllertester.testresult.model.PipelineTestDetails;
import com.codescroll.plugins.controllertester.testresult.model.TestResult;
import com.codescroll.plugins.controllertester.testresult.model.TestResultSummary;
import com.codescroll.plugins.controllertester.testresult.processor.TestResultParser;
import com.codescroll.plugins.controllertester.testresult.storage.CTTestResultStorage;
import com.codescroll.plugins.controllertester.testresult.storage.FileCTTestResultStorage;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.FilePath;
import hudson.Launcher;
import hudson.model.AbstractProject;
import hudson.model.Descriptor;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.Saveable;
import hudson.model.TaskListener;
import hudson.tasks.BuildStepDescriptor;
import hudson.tasks.BuildStepMonitor;
import hudson.tasks.Publisher;
import hudson.tasks.Recorder;
import hudson.util.DescribableList;
import io.jenkins.plugins.junit.storage.FileJunitTestResultStorage;
import io.jenkins.plugins.junit.storage.JunitTestResultStorage;
import jenkins.tasks.SimpleBuildStep;

/**
 * Generates HTML report from JUnit test result XML files.
 *
 * @author Kohsuke Kawaguchi
 */
public class CTTestResultArchiver extends Recorder implements SimpleBuildStep, CTTask {

    private static final Logger LOGGER = Logger.getLogger(CTTestResultArchiver.class.getName());

    /**
     * {@link FileSet} "includes" string, like "foo/bar/*.xml"
     */
    private final String testResults;

    /**
     * {@link TestDataPublisher}s configured for this archiver, to process the recorded data.
     * For compatibility reasons, can be null.
     * @since 1.320
     */
    private DescribableList<TestDataPublisher, Descriptor<TestDataPublisher>> testDataPublishers;

    @DataBoundConstructor
    public CTTestResultArchiver(String testResults) {
        this.testResults = testResults;
    }

    private static TestResult parse(@NonNull CTTask task, PipelineTestDetails pipelineTestDetails,
                                    String expandedTestResults, Run<?,?> run, @NonNull FilePath workspace,
                                    Launcher launcher, TaskListener listener)
            throws IOException, InterruptedException {
		return new TestResultParser().parseResult(expandedTestResults, run, pipelineTestDetails, workspace, launcher,
				listener);
    }

    @Override
    public void perform(Run<?, ?> run, FilePath workspace, Launcher launcher, TaskListener listener)
    		throws InterruptedException, IOException {
    	parseAndSummarize(this, null, run, workspace, launcher, listener);
    }

    public static TestResultSummary parseAndSummarize(@NonNull CTTask task, PipelineTestDetails pipelineTestDetails,
                                                  Run<?, ?> build, FilePath workspace, Launcher launcher, TaskListener listener)
            throws InterruptedException, IOException {
        CTTestResultStorage storage = CTTestResultStorage.find();
        if (storage instanceof FileCTTestResultStorage) {
            listener.getLogger().println(Messages.CTTestResultArchiver_Recording());
        } // else let storage decide what to print

        String testResults = build.getEnvironment(listener).expand(task.getTestResults());

        TestResult result;
        TestResultSummary summary;
        if (storage instanceof FileCTTestResultStorage) {
            result = parse(task, pipelineTestDetails, testResults, build, workspace, launcher, listener);
            summary = null; // see below
        } else {
            result = new TestResult(storage.load(build.getParent().getFullName(), build.getNumber())); // irrelevant
			summary = new TestResultParser().summarizeResult(testResults, build, pipelineTestDetails, workspace,
					launcher, listener, storage);
        }

        synchronized (build) {
            // TODO can the build argument be omitted now, or is it used prior to the call to addAction?
            CTTestResultAction action = build.getAction(CTTestResultAction.class);
            boolean appending;
            if (action == null) {
                appending = false;
                action = new CTTestResultAction(build, result, listener);
            } else {
                appending = true;
                if (storage instanceof FileCTTestResultStorage) {
                    result.freeze(action);
                    action.mergeResult(result, listener);
                }
            }
            if (summary == null) {
                assert storage instanceof FileCTTestResultStorage;
                // Cannot do this above since the result has not yet been frozen.
                summary = new TestResultSummary(result);
            }
            if (summary.getTotalCount() == 0 && /* maybe a secondary effect */ build.getResult() != Result.FAILURE) {
                listener.getLogger().println(Messages.CTTestResultArchiver_ResultIsEmpty());
            }

            if (task.getTestDataPublishers() != null) {
                for (TestDataPublisher tdp : task.getTestDataPublishers()) {
                    Data d = tdp.contributeTestData(build, workspace, launcher, listener, result);
                    if (d != null) {
                        action.addData(d);
                    }
                }
            }

            if (appending) {
                build.save();
            } else if (summary.getTotalCount() > 0) {
                build.addAction(action);
            }

            return summary;
        }
    }

    @Override
    public BuildStepMonitor getRequiredMonitorService() {
        return BuildStepMonitor.NONE;
    }

    @Override
    public String getTestResults() {
        return testResults;
    }

    @NonNull
    @Override
    public List<TestDataPublisher> getTestDataPublishers() {
        return testDataPublishers == null ? Collections.emptyList() : testDataPublishers;
    }

    /**
     * @param testDataPublishers Test data publishers.
     *
     * @since 1.2
     */
    @DataBoundSetter public final void setTestDataPublishers(@NonNull List<TestDataPublisher> testDataPublishers) {
        this.testDataPublishers = new DescribableList<>(Saveable.NOOP);
        this.testDataPublishers.addAll(testDataPublishers);
    }

    private static final long serialVersionUID = 1L;

    @Symbol("ctTestResultReport")
    @Extension
    public static class DescriptorImpl extends BuildStepDescriptor<Publisher> {
        @Override
        public String getDisplayName() {
            return Messages.CTTestResultArchiver_DisplayName();
        }

        @Override
        public boolean isApplicable(Class<? extends AbstractProject> jobType) {
            return true;
        }

    }
}
