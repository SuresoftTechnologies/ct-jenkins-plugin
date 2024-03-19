package com.codescroll.plugins.controllertester.testresult.storage;

import java.io.IOException;

import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.Beta;
import org.kohsuke.stapler.DataBoundConstructor;

import hudson.Extension;
import hudson.model.Run;

@Extension
@Restricted(Beta.class)
public class FileCTTestResultStorage extends CTTestResultStorage {

    @DataBoundConstructor
    public FileCTTestResultStorage() {
    }

    @Override
    public RemotePublisher createRemotePublisher(Run<?, ?> build) throws IOException {
        return null;
    }

    @Override
    public TestResultImpl load(String job, int build) {
        return null;
    }

}
