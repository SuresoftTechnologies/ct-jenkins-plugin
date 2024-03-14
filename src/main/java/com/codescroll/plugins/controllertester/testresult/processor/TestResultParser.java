/*
 * The MIT License
 *
 * Copyright (c) 2009, Yahoo!, Inc.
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
package com.codescroll.plugins.controllertester.testresult.processor;

import hudson.model.TaskListener;
import hudson.*;
import hudson.model.AbstractBuild;
import hudson.model.Run;
import hudson.remoting.VirtualChannel;

import java.io.IOException;
import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

import jenkins.MasterToSlaveFileCallable;

import org.apache.tools.ant.types.FileSet;

import com.codescroll.plugins.controllertester.testresult.Messages;
import com.codescroll.plugins.controllertester.testresult.model.CTTestResult;
import com.codescroll.plugins.controllertester.testresult.model.PipelineTestDetails;
import com.codescroll.plugins.controllertester.testresult.model.TestResult;
import com.codescroll.plugins.controllertester.testresult.model.TestResultSummary;
import com.codescroll.plugins.controllertester.testresult.storage.CTTestResultStorage;
import com.codescroll.plugins.controllertester.testresult.storage.CTTestResultStorage.RemotePublisher;

import org.apache.tools.ant.DirectoryScanner;

/**
 * Parse some JUnit xml files and generate a TestResult containing all the
 * results parsed.
 */
@Extension // see TestResultParser.all
public class TestResultParser {

    private static final Logger LOGGER = Logger.getLogger(TestResultParser.class.getName());

    @Deprecated
    public CTTestResult parse(String testResultLocations, AbstractBuild build, Launcher launcher, TaskListener listener) throws InterruptedException, IOException {
    	if (Util.isOverridden(TestResultParser.class, getClass(), "parseResult", String.class, Run.class, FilePath.class, Launcher.class, TaskListener.class)) {
            FilePath workspace = build.getWorkspace();
            if (workspace == null) {
                throw new AbortException("no workspace in " + build);
            }
            return (CTTestResult) parseResult(testResultLocations, build, workspace, launcher, listener);
        } else {
            throw new AbstractMethodError("you must override parseResult");
        }
    }

    @Deprecated
    public CTTestResult parseResult(String testResultLocations, Run<?,?> build, FilePath workspace,
                                  Launcher launcher, TaskListener listener)
            throws InterruptedException, IOException {
        return parseResult(testResultLocations, build, null, workspace, launcher, listener);
    }

    public TestResult parseResult(String testResultLocations, Run<?,?> build, PipelineTestDetails pipelineTestDetails,
                                  FilePath workspace, Launcher launcher, TaskListener listener)
            throws InterruptedException, IOException {
		return workspace.act(new DirectParseResultCallable(testResultLocations, build, pipelineTestDetails, listener));
    }

    public TestResultSummary summarizeResult(String testResultLocations, Run<?,?> build, PipelineTestDetails pipelineTestDetails,
                                  FilePath workspace, Launcher launcher, TaskListener listener, CTTestResultStorage storage)
            throws InterruptedException, IOException {
		return workspace.act(new StorageParseResultCallable(testResultLocations, build, pipelineTestDetails, listener,
				storage.createRemotePublisher(build)));
    }

    private static abstract class ParseResultCallable<T> extends MasterToSlaveFileCallable<T> {

		private static final long serialVersionUID = 1L;
		private static final Logger LOGGER = Logger.getLogger(ParseResultCallable.class.getName());

        private final long buildStartTimeInMillis;

        private final long buildTimeInMillis;
        private final String testResults;
        private final long nowMaster;
        private final PipelineTestDetails pipelineTestDetails;
        private final TaskListener listener;

		private ParseResultCallable(String testResults, Run<?, ?> build, PipelineTestDetails pipelineTestDetails,
				TaskListener listener) {
			this.buildStartTimeInMillis = build.getStartTimeInMillis();
			this.buildTimeInMillis = build.getTimeInMillis();
			this.testResults = testResults;
			this.nowMaster = System.currentTimeMillis();
			this.pipelineTestDetails = pipelineTestDetails;
			this.listener = listener;
		}

        @Override
        public T invoke(File ws, VirtualChannel channel) throws IOException {
            final long nowSlave = System.currentTimeMillis();
            FileSet fs = Util.createFileSet(ws, testResults);
            DirectoryScanner ds = fs.getDirectoryScanner();
            TestResult result;
            String[] files = ds.getIncludedFiles();
            if (files.length > 0) {
                // not sure we can rely seriously on those timestamp so let's take the smaller one...
                long filesTimestamp = Math.min(buildStartTimeInMillis,buildTimeInMillis);
                // previous mode buildStartTimeInMillis + (nowSlave - nowMaster);
                if(LOGGER.isLoggable(Level.FINE)) {
                    LOGGER.fine("buildStartTimeInMillis:" + buildStartTimeInMillis
                            + ",buildTimeInMillis:" + buildTimeInMillis + ",filesTimestamp:" + filesTimestamp + ",nowSlave:"
                            + nowSlave + ",nowMaster:" + nowMaster);
                }
                result = new TestResult(filesTimestamp, ds, pipelineTestDetails);
                result.tally();
            } else {
                listener.getLogger().println(Messages.CTTestResultArchiver_NoTestReportFound());
                result = new TestResult();
            }
            return handle(result);
        }

        protected abstract T handle(TestResult result) throws IOException;

    }

    private static final class DirectParseResultCallable extends ParseResultCallable<TestResult> {

		private static final long serialVersionUID = 1L;

		DirectParseResultCallable(String testResults, Run<?, ?> build, PipelineTestDetails pipelineTestDetails,
				TaskListener listener) {
            super(testResults, build, pipelineTestDetails, listener);
        }

        @Override
        protected TestResult handle(TestResult result) throws IOException {
            return result;
        }

    }

    private static final class StorageParseResultCallable extends ParseResultCallable<TestResultSummary> {

		private static final long serialVersionUID = 1L;
		private final RemotePublisher publisher;

		StorageParseResultCallable(String testResults, Run<?, ?> build, PipelineTestDetails pipelineTestDetails,
				TaskListener listener, RemotePublisher publisher) {
            super(testResults, build, pipelineTestDetails, listener);
            this.publisher = publisher;
        }

        @Override
        protected TestResultSummary handle(TestResult result) throws IOException {
            publisher.publish(result, super.listener);
            return new TestResultSummary(result);
        }

    }

}
