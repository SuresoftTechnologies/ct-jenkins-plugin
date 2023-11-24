package com.codescroll.plugins.util;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import hudson.FilePath;

public class TestTarget {
	private static final FilePath OLD_FILE_1_c = new FilePath(new File("D:/oldFiles/temp/file1.c"));
	private static final FilePath OLD_FILE_7_1_c = new FilePath(new File("D:/oldFiles/temp/file7.c"));
	private static final FilePath OLD_FILE_2_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir1/file2.c"));
	private static final FilePath OLD_FILE_3_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir1/file3.c"));
	private static final FilePath OLD_FILE_4_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir1/file4.c"));
	private static final FilePath OLD_FILE_7_2_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir1/subdir1_1/file7.c"));
	private static final FilePath OLD_FILE_8_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir2/subdir2_1/file8.c"));
	private static final FilePath OLD_FILE_9_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir3/subdir3_1/file9.c"));
	private static final FilePath OLD_FILE_10_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir4/subdir4_1/file10.c"));
	private static final FilePath OLD_FILE_11_c = new FilePath(new File("D:/oldFiles/temp/dir/subdir5/subdir5_1/file11.c"));
	
	private static final FilePath NEW_FILE_1_c = new FilePath(new File("D:/newFiles/src/file1.c"));
	private static final FilePath NEW_FILE_7_1_c = new FilePath(new File("D:/newFiles/src/dir/file7.c"));
	private static final FilePath NEW_ADDEDFILE_c = new FilePath(new File("D:/newFiles/src/dir/addedfile.c"));
	private static final FilePath NEW_FILE_2_c = new FilePath(new File("D:/newFiles/src/dir/subdir1/file2.c"));
	private static final FilePath NEW_FILE_3_c = new FilePath(new File("D:/newFiles/src/dir/subdir1/file3.c"));
	private static final FilePath NEW_FILE_4_c = new FilePath(new File("D:/newFiles/src/dir/subdir1/file4.c"));
	private static final FilePath NEW_FILE_7_2_c = new FilePath(new File("D:/newFiles/src/dir/subdir1/subdir1_1/file7.c"));
	private static final FilePath NEW_FILE_8_c = new FilePath(new File("D:/newFiles/src/dir/subdir2/subdir2_1/file8.c"));
	private static final FilePath NEW_FILE_9_c = new FilePath(new File("D:/newFiles/src/dir/subdir3/subdir3_1/file9.c"));
	private static final FilePath NEW_FILE_10_c = new FilePath(new File("D:/newFiles/src/dir/subdir4/subdir4_1/file10.c"));
	private static final FilePath NEW_FILE_11_c = new FilePath(new File("D:/newFiles/src/dir/subdir4/subdir4_1/file11.c"));
	
	// original : 동일한 파일명이 없는 경우
	public static List<FilePath> getOriginFilesThatDoNotHaveSameFileName() {
		return Arrays.asList(OLD_FILE_1_c, OLD_FILE_2_c, OLD_FILE_3_c, OLD_FILE_4_c, OLD_FILE_7_2_c, OLD_FILE_8_c, OLD_FILE_9_c, OLD_FILE_10_c, OLD_FILE_11_c);
	}
	
	// original : 내부에 동일한 파일명이 있는 경우
	public static List<FilePath> getOriginFilesThatSomeFileNamesAreSame() {
		return Arrays.asList(OLD_FILE_1_c, OLD_FILE_7_1_c, OLD_FILE_2_c, OLD_FILE_3_c, OLD_FILE_4_c, OLD_FILE_7_2_c, OLD_FILE_8_c, OLD_FILE_9_c, OLD_FILE_10_c, OLD_FILE_11_c);
	}
	
	// new : 내부에 동일한 파일명이 없고 소스코드가 동일한 경우
	public static List<FilePath> getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged() {
		return Arrays.asList(NEW_FILE_1_c, NEW_FILE_2_c, NEW_FILE_3_c, NEW_FILE_4_c, NEW_FILE_7_2_c, NEW_FILE_8_c, NEW_FILE_9_c, NEW_FILE_10_c, NEW_FILE_11_c);
	}

	// new : 파일명이 동일한 경우가 있고 소스코드가 동일한 경우
	public static List<FilePath> getNewFilesThatSomeFileNamesAreSameAndFilesAreNotChanged() {
		return Arrays.asList(NEW_FILE_1_c, NEW_FILE_7_1_c, NEW_FILE_2_c, NEW_FILE_3_c, NEW_FILE_4_c, NEW_FILE_7_2_c, NEW_FILE_8_c, NEW_FILE_9_c, NEW_FILE_10_c, NEW_FILE_11_c);
	}
	
	// new : 내부에 동일한 파일명이 없고 소스코드가 추가된 경우
	public static List<FilePath> getNewFilesThatDoNotHaveSameFileNameAndFilesAreAdded() {
		return Arrays.asList(NEW_FILE_1_c, NEW_ADDEDFILE_c, NEW_FILE_2_c, NEW_FILE_3_c, NEW_FILE_4_c, NEW_FILE_7_2_c, NEW_FILE_8_c, NEW_FILE_9_c, NEW_FILE_10_c, NEW_FILE_11_c);
	}

	// new : 파일명이 동일한 경우가 있고 소스코드가 추가된 경우
	public static List<FilePath> getNewFilesThatSomeFileNamesAreSameAndFilesAreAdded() {
		return Arrays.asList(NEW_FILE_1_c, NEW_FILE_7_1_c, NEW_ADDEDFILE_c, NEW_FILE_2_c, NEW_FILE_3_c, NEW_FILE_4_c, NEW_FILE_7_2_c, NEW_FILE_8_c, NEW_FILE_9_c, NEW_FILE_10_c, NEW_FILE_11_c);
	}
	
	// 동일한 파일명끼리 맵핑되었는지 확인하는 경우 사용되는 오라클
	public static Map<FilePath, FilePath> getFileMapThatDoNotHaveSameFileName() {
		List<FilePath> keyList = getNewFilesThatDoNotHaveSameFileNameAndFilesAreNotChanged();
		List<FilePath> valueList = getOriginFilesThatDoNotHaveSameFileName();
		
		return IntStream.range(0, keyList.size())
				  .boxed()
				  .collect(Collectors.toMap(keyList::get, valueList::get));
	}
}
