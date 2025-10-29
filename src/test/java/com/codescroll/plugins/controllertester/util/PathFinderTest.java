package com.codescroll.plugins.controllertester.util;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.codescroll.plugins.util.TestTarget;

import hudson.FilePath;

public class PathFinderTest {
	
	private static final String SOURCE_TREE_PATH = "/PathFinderTest/sourceTree/";
	private static final String SOURCE_TREE_ORACLE_REGEX = "file2.sln | config | HEAD";
	
	private static final FilePath PATH_CASE = new FilePath(new File("D:/newFiles/src/dir/subdir3/subdir3_1/changedfile.c"));

	private static final FilePath PATH_CASE_ORACLE = new FilePath(new File("D:/oldFiles/temp/dir/subdir3/subdir3_1/file9.c"));
	private static final FilePath COMMON_PATH_ORACLE = new FilePath(new File("D:/newFiles/src/dir/subdir1"));
	
	/**
	 * 프로젝트 소스코드와 git에서 클론해온 소스코드를 비교해서 common path를 찾아줌
	 * 이 때, 기존 프로젝트 소스코드와 맵핑되는 클론된 소스코드가 유일할 경우 해당 경로를 리턴
	 * @throws IOException
	 */
	@Test
	public void check_common_path_if_same_file_name_does_not_exist() throws IOException {
		
		List<FilePath> originalFiles = TestTarget.getOriginFilesThatDoNotHaveSameFileName();
		List<FilePath> newFiles = TestTarget.getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged();
		
		Map<String, FilePath> originSourceMap = originalFiles
													.stream()
													.collect(toMap(FilePath::getName, f -> f, (k1, k2) -> k1));
		
		FilePath resultPath = PathFinder.findMostCommonPath(originSourceMap, newFiles);
		
		assertThat(resultPath).isEqualTo(COMMON_PATH_ORACLE);
	}
	
	/**
	 * 프로젝트 소스코드와 git에서 클론해온 소스코드를 비교해서 common path를 찾아줌
	 * 이 때, 기존 프로젝트 소스코드와 맵핑되는 클론된 소스코드가 여러 개일 경우(파일명이 같은 코드가 여러 개일 경우) 부모 경로의 빈도수를 계산해서 가장 높은 빈도수의 경로를 리턴
	 * @throws IOException
	 */
	@Test
	public void check_common_path_if_same_file_name_exists() throws IOException {
		
		List<FilePath> originalFiles = TestTarget.getOriginFilesThatSomeFileNamesAreSame();
		List<FilePath> newFiles = TestTarget.getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged();
		
		Map<String, FilePath> originSourceMap = originalFiles
													.stream()
													.collect(toMap(FilePath::getName, f -> f, (k1, k2) -> k1));
		
		FilePath resultPath = PathFinder.findMostCommonPath(originSourceMap, newFiles);
		
		assertThat(resultPath).isEqualTo(COMMON_PATH_ORACLE);
	}
	
	/**
	 * 디렉터리 내부의 모든 파일의 경로 중 테스트에서 사용할 수 있는 확장자만 필터링하는지 확인
	 * @throws Exception 
	 */
	@Test
	public void check_if_all_files_for_test_can_be_found() throws Exception {
		
		FilePath fileTreePath = new FilePath(new File(getClass().getResource(SOURCE_TREE_PATH).getFile()));
		List<FilePath> resultSourceFiles = PathFinder.findSourceFilesIn(fileTreePath);
		
		assertThat(resultSourceFiles).isNotEmpty()
									.filteredOn(r -> r.getName().matches(SOURCE_TREE_ORACLE_REGEX))
									.isEmpty();
	}
	
	/**
	 * 클론된 대상 소스코드 파일 경로와 가장 유사한 프로젝트 소스코드 경로를 리턴하는 함수를 체크
	 */
	@Test
	public void check_closest_source_path_if_file_name_is_changed() {
		FilePath actualPath = PathFinder.getClosestSourcePath(PATH_CASE, TestTarget.getOriginFilesThatSomeFileNamesAreSame());
		assertThat(actualPath).isEqualTo(PATH_CASE_ORACLE);
	}
}
