package com.codescroll.plugins.controllertester.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.codescroll.plugins.util.TestTarget;
import com.codescroll.plugins.util.TestUtils;
import com.google.common.collect.Lists;

import hudson.FilePath;

public class GitRepositoryUtilTest {
	
	private static final String FILE_ADDED_ORACLE = "D:/newFiles/src/dir/addedfile.c";
	
	/**
	 * 기존 프로젝트 소스코드 구조와 클론해온 소스코드 구조가 동일한 경우
	 * 기존과 새 소스코드 구조 상 차이가 없으므로 oracle은 empty
	 * @throws IOException
	 */
	@Test
	public void check_only_in_original_if_files_are_not_changed() throws IOException {
		List<FilePath> originalFiles = TestTarget.getOriginFilesThatDoNotHaveSameFileName();
		List<FilePath> newFiles = TestTarget.getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged();
		List<FilePath> oracleFiles = Lists.newArrayList();
		
		// [테스트 대상] getFilesOnlyInOriginals
		List<FilePath> resultFiles = TestUtils.stringsToFilePaths(GitRepositoryUtil.getFilesOnlyInOriginals(originalFiles, newFiles));
		
		// 오라클과 리턴값 비교
		assertThat(resultFiles).isEqualTo(oracleFiles);
	}
	
	/**
	 * 클론해온 소스코드에 새로운 파일이 추가된 경우 (즉, 변경사항이 있는 경우)
	 * 클론해온 소스코드 기준으로 기존 프로젝트 소스코드 구조를 비교했을 때의 oracle은 "새로운 파일 경로"가 됨
	 * @throws IOException
	 */
	@Test
	public void check_only_in_original_if_a_file_is_added_to_project() throws IOException {
		List<FilePath> originalFiles = TestTarget.getOriginFilesThatSomeFileNamesAreSame();
		List<FilePath> newFiles = TestTarget.getNewFilesThatSomeFileNamesAreSameAndFilesAreAdded();
		List<FilePath> oracleFiles = Lists.newArrayList(new FilePath(new File(FILE_ADDED_ORACLE)));
		
		// [테스트 대상] getFilesOnlyInOriginals
		List<FilePath> resultFiles = TestUtils.stringsToFilePaths(GitRepositoryUtil.getFilesOnlyInOriginals(newFiles, originalFiles));
		
		// 오라클과 리턴값 비교
		assertThat(resultFiles).isEqualTo(oracleFiles);
	}
	
	/**
	 * 기존 프로젝트 소스코드와 클론한 소스코드가 적절하게 맵핑되었는지 확인
	 * @throws Exception
	 */
	@Test
	public void check_if_file_paths_are_properly_mapped() throws Exception {

		List<FilePath> originFiles = TestTarget.getOriginFilesThatDoNotHaveSameFileName();
		List<FilePath> newFiles = TestTarget.getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged();
		Map<FilePath, FilePath> oracleMap = TestTarget.getFileMapThatDoNotHaveSameFileName();
		
		// [테스트 대상] 파일 경로 맵핑
		Map<FilePath, FilePath> resultMap = GitRepositoryUtil.getMappingFilePathPairs(originFiles, newFiles);
		
		// 오라클과 리턴값 비교
		assertThat(resultMap).isEqualTo(oracleMap);
	}
}
