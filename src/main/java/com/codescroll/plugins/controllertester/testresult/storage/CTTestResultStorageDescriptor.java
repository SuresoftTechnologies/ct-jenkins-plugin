package com.codescroll.plugins.controllertester.testresult.storage;

import hudson.DescriptorExtensionList;
import hudson.model.Descriptor;
import jenkins.model.Jenkins;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.Beta;

@Restricted(Beta.class)
public class CTTestResultStorageDescriptor extends Descriptor<CTTestResultStorage> {
    public static DescriptorExtensionList<CTTestResultStorage, CTTestResultStorageDescriptor> all() {
        return Jenkins.get().getDescriptorList(CTTestResultStorage.class);
    }
}
