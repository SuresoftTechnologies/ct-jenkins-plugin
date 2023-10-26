package com.codescroll.plugins.controllertester.model;

public enum License {
	NONE("0"),
	FLOATING("1"),
	NODELOCKED("2");
	
	private String licenseNumber;
	
	private License(String licenseNumber) {
		this.licenseNumber = licenseNumber;
	}
	
	public String getLicenseNumber() {
		return licenseNumber;
	}
	
	public static String getLicenseOption(String option) {
		
		if (option.equals(FLOATING.name())) {
			return FLOATING.getLicenseNumber();
			
		} else if (option.equals(NODELOCKED.name())) {
			return NODELOCKED.getLicenseNumber();
			
		} else {
			return NONE.getLicenseNumber();
		}
		
	}
}
