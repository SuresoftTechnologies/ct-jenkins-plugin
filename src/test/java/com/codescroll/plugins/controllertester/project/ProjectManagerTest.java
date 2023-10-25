package com.codescroll.plugins.controllertester.project;

import org.junit.Test;

public class ProjectManagerTest {
	// 소스코드나 디렉터리 파일명 변경 없이 완벽하게 일치하는 경우
	/*
	 * a
	 * ㄴ b
	 * 	ㄴ file1.c
	 * 	ㄴ file2.c
	 * 	ㄴ file3.c
	 * ㄴ c
	 * ㄴ d
	 */
	
	// 한 개의 소스코드 파일명만 변경된 경우
	// 여러 개의 소스코드 파일명만 변경된 경우
	// 한 개의 디렉터리명만 변경된 경우
	// 여러 개의 디렉터리명이 변경된 경우
	// 기존에 있던 소스코드가 다른 하위 경로로 이동한 경우
	@Test
	public void testGetSourceRootPath() {
		
	}
}
