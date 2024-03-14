package com.codescroll.plugins.controllertester.testresult.storage;

import hudson.DescriptorExtensionList;
import hudson.Extension;
import hudson.ExtensionList;
import jenkins.model.GlobalConfiguration;
import net.sf.json.JSONObject;
import org.jenkinsci.Symbol;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.Beta;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.DataBoundSetter;
import org.kohsuke.stapler.StaplerRequest;

@Extension
@Restricted(Beta.class)
@Symbol("ctTestResultStorage")
public class CTTestResultStorageConfiguration extends GlobalConfiguration {
    
    private CTTestResultStorage storage = new FileCTTestResultStorage();

    @DataBoundConstructor
    public CTTestResultStorageConfiguration() {
        load();
    }

    @DataBoundSetter
    public void setStorage(CTTestResultStorage storage) {
        this.storage = storage;
    }

    public CTTestResultStorage getStorage() {
        return storage;
    }

    @Override
    public boolean configure(StaplerRequest req, JSONObject json) {
        req.bindJSON(this, json);
        save();
        return true;
    }

    public static CTTestResultStorageConfiguration get() {
        return ExtensionList.lookupSingleton(CTTestResultStorageConfiguration.class);
    }

    public DescriptorExtensionList<CTTestResultStorage, CTTestResultStorageDescriptor> getDescriptors() {
        return CTTestResultStorageDescriptor.all();
    }
}
