package com.codescroll.plugins.controllertester;

import hudson.model.Run;
import jenkins.model.RunAction2;

public class CTSelfHealingAction implements RunAction2 {
	
	private transient Run run;
	private final SelfHealingResult selfHealingResult;
	
	public CTSelfHealingAction(SelfHealingResult selfHealingResult) {
		this.selfHealingResult = selfHealingResult;
	}
	
	public Run getRun() { return run; }
	
	public SelfHealingResult getSelfHealingResult() { return selfHealingResult; }
	
	@Override
	public String getIconFileName() {
		if (selfHealingResult.successfulResultExist()) {			
			return "/plugin/ct-jenkins-plugin/icons/jenkins_self_healing_summary.png";
		}
		return null;
	}

	@Override
	public String getDisplayName() {
		return Messages.CTSelfHealingAction_DisplayName();
	}

	@Override
	public String getUrlName() {
		if (selfHealingResult.successfulResultExist()) {			
			return "self-healing";
		}
		return null;
	}

	@Override
	public void onAttached(Run<?, ?> run) {
		this.run = run;
	}

	@Override
	public void onLoad(Run<?, ?> run) {
		this.run = run;
	}
}
