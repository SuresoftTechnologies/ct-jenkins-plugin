package com.codescroll.plugins.controllertester.model;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class ResourceMap {

	@SerializedName("CLASS")
	private List<ClassResource> clazz = new ArrayList<>();
	
	@SerializedName("FUNCTION")
	private List<FunctionResource> function = new ArrayList<>();
	
	@SerializedName("CLASS_CODE")
	private List<ClassCodeResource> classCode = new ArrayList<>();
    
	@SerializedName("GLOBAL")
	private List<GlobalVariableResource> global = new ArrayList<>();
	
	@SerializedName("FAULT_INJECTION")
	private List<FaultInjectionResource> faultInjection = new ArrayList<>();
	
	@SerializedName("TEST")
	private List<TestResource> test = new ArrayList<>();

	public List<ClassResource> getClazz() {
		return clazz;
	}
	
	public List<FunctionResource> getFunction() {
		return function;
	}
	
	public List<ClassCodeResource> getClassCode() {
		return classCode;
	}
	
	public List<GlobalVariableResource> getGlobal() {
		return global;
	}
	
	public List<FaultInjectionResource> getFaultInjection() {
		return faultInjection;
	}
	
	public List<TestResource> getTest() {
		return test;
	}
   
    public class ClassResource {
        private String oldClassName;
        private String newClassName;

        public String getOldClassName() {
        	return oldClassName;
        }
        
        public String getNewClassName() {
			return newClassName;
		}
    }
    
    public class FunctionResource {
        private String oldFunctionName;
        private String newFunctionName;

        public String getOldFunctionName() {
            return oldFunctionName;
        }

        public String getNewFunctionName() {
            return newFunctionName;
        }
    }
    
    public class ClassCodeResource {
    	private String rawTypeName; 
    	private String classCodeDisplayName;
    	
    	public String getRawTypeName() {
    		return rawTypeName;
    	}

    	public String getClassCodeDisplayName() {
			return classCodeDisplayName;
		}
    }
    
    public class GlobalVariableResource {
    	private String variable;
    	
    	public String getVariable() {
			return variable;
		}
    }

    public class FaultInjectionResource {
    	private String function;
    	
    	public String getFunction() {
			return function;
		}
    }
    
    public class TestResource {
        private String testName;

        public String getTestName() {
            return testName;
        }
    }
}
