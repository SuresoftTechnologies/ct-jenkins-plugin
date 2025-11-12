package com.codescroll.plugins.controllertester.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.junit.Rule;
import org.junit.Test;
import org.jvnet.hudson.test.JenkinsRule;

import com.codescroll.plugins.controllertester.model.MappingFile.MappingFileInfo;
import com.codescroll.plugins.util.TestUtils;

import hudson.FilePath;
import hudson.model.FreeStyleProject;

public class MappingFileTest {
	
	@Rule
	public JenkinsRule jenkins = new JenkinsRule();
	
	/**
	 * Windows 환경에서 매핑 파일을 올바르게 로드하는지 확인하는 테스트
	 * @throws Exception
	 */
	@Test
	public void check_if_windows_mapping_file_is_loaded() throws Exception {
		// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
		FilePath csvFile = create_temp_csv_file(workspace, WINDOWS_MULTI_ROOT_CSV_BEFORE_202412);
		
		// [테스트 대상] mapping file 생성
		MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
		MappingFileInfo result = mappingFile.parseCsvFile(csvFile);
		
		assertThat(result.getCsvContents()).hasSize(4); // 헤더 + 3개 데이터
		assertThat(result.getOriginalSourceFiles()).hasSize(3);
		assertThat(result.getOriginalSourceFiles().get(0))
				.isEqualTo("C:\\Users\\user\\Desktop\\mapping_root\\src\\brake_controller.c");
	}
    
	/**
	 * 리눅스 환경에서 매핑 파일을 올바르게 로드하는지 확인하는 테스트
	 * @throws Exception
	 */
    @Test
    public void check_if_linux_mapping_file_is_loaded() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        FilePath csvFile = create_temp_csv_file(workspace, LINUX_SINGLE_ROOT_CSV_AFTER_202412);

		// [테스트 대상] mapping file 생성
		MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
		MappingFileInfo result = mappingFile.parseCsvFile(csvFile);

		assertThat(result.getCsvContents()).hasSize(5); // 헤더 + 4개 데이터
		assertThat(result.getOriginalSourceFiles()).hasSize(4);
		assertThat(result.getOriginalSourceFiles().get(1)) // 첫 번째 소스 파일
				.isEqualTo("/home/user/mapping_root/src/brake_controller.c");
    }
    
    /**
     * 잘못된 CSV 형식이 예외를 발생시키는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_invalid_csv_format_throws_exception() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        // 3번째 컬럼이 비어있는 잘못된 형식
        String invalidCsv = String.join("\n",
            CSV_HEADER,
            "1,C:\\test\\file.c,", // 컬럼이 세 개임
            "2,C:\\test\\file2.c,C:\\target\\file2.c,"
        );
        FilePath csvFile = create_temp_csv_file(workspace, invalidCsv);
        
        MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> mappingFile.parseCsvFile(csvFile));
        
        assertThat(exception).message().startsWith("Invalid mapping file format");
    }
    
    /**
     * 윈도우 경로가 젠킨스 워크스페이스 경로로 올바르게 대체되는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_windows_paths_are_replaced_correctly() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        FilePath csvFile = create_temp_csv_file(workspace, WINDOWS_SINGLE_ROOT_CSV_BEFORE_202412);
        
        MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
        MappingFileInfo mappingInfo = mappingFile.parseCsvFile(csvFile);
        Entry<List<String>, List<String>> result = mappingFile.replaceCsvContents(mappingInfo);        
        List<String> sourceRoots = result.getKey();
        List<String> newCsvContents = result.getValue();
        
        assertThat(sourceRoots).hasSize(1);
        assertThat(sourceRoots.get(0)).endsWith("mapping_root\\src");
        assertThat(newCsvContents.get(1).split(",")[2]).startsWith(workspace.getRemote());
    }
    
    /**
     * 윈도우 멀티 루트 MappingFile이 올바르게 처리되는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_multi_drive_paths_are_handled() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        FilePath csvFile = create_temp_csv_file(workspace, WINDOWS_MULTI_ROOT_CSV_AFTER_202412);
        
        MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
        MappingFileInfo mappingInfo = mappingFile.parseCsvFile(csvFile);
        Entry<List<String>, List<String>> result = mappingFile.replaceCsvContents(mappingInfo);
        
        List<String> sourceRoots = result.getKey();
        assertThat(sourceRoots).hasSize(2);
		assertThat(sourceRoots)
			.extracting(root -> root.substring(0, 2))
			.containsExactlyInAnyOrder("C:", "D:");
	}
    
    /**
     * 윈도우 환경에서 공통 경로 추출이 올바르게 작동하는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_common_path_extraction_works_for_windows() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        List<String> paths = Arrays.asList(
            "C:\\Users\\user\\Desktop\\project\\src\\brake_controller.c",
            "C:\\Users\\user\\Desktop\\project\\src\\communication.c",
            "C:\\Users\\user\\Desktop\\project\\include\\header.h"
        );
        
        MappingFile mappingFile = new TestMappingFile(workspace, "");
        Map<String, String> result = mappingFile.extractCommonTopPath(paths);
        
        assertThat(result).hasSize(1);
        assertThat(result).containsKey("C");
        assertThat(result.get("C")).isEqualTo("C:\\Users\\user\\Desktop\\project");
    }
    
    /**
     * 리눅스 환경에서 공통 경로 추출이 올바르게 작동하는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_common_path_extraction_works_for_linux() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        List<String> paths = Arrays.asList(
            "/home/user/project/src/brake_controller.c",
            "/home/user/project/src/communication.c",
            "/home/user/project/include/header.h"
        );
        
        MappingFile mappingFile = new TestMappingFile(workspace, "");
        Map<String, String> result = mappingFile.extractCommonTopPath(paths);
        
        assertThat(result).hasSize(1);
        assertThat(result).containsKey("/");
        assertThat(result.get("/")).isEqualTo("/home/user/project");
    }
    
    /**
     * Mapping 파일에 빈 경로가 있을 때 New Path에 원본 경로가 사용되는지 확인하는 테스트
     * @throws Exception
     */
    @Test
    public void check_if_empty_path_list_works() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        String newPathEmptyCsv = String.join("\n",
            CSV_HEADER,
            "1,C:\\test\\file.c,,",
            "2,C:\\test\\file2.c,,"
        );
        FilePath csvFile = create_temp_csv_file(workspace, newPathEmptyCsv);
        
		// [테스트 대상] mapping file 생성
		MappingFile mappingFile = new TestMappingFile(workspace, csvFile.getRemote());
		MappingFileInfo result = mappingFile.parseCsvFile(csvFile);

		assertThat(result.getCsvContents()).hasSize(3); // 헤더 + 2개 데이터
		assertThat(result.getOriginalSourceFiles()).hasSize(2);
		assertThat(result.getCsvContents().get(1)).isEqualTo("1,C:\\test\\file.c,C:\\test\\file.c,");
	}

	/**
	 * 경로 리스트에서 공통 최상위 경로를 올바르게 찾는지 확인하는 테스트
	 * @throws Exception
	 */
    @Test
    public void check_if_common_path_finding_works() throws Exception {
    	// 젠킨스 프로젝트 및 워크스페이스 생성
		FreeStyleProject project = TestUtils.createProject(jenkins);
		FilePath workspace = jenkins.jenkins.getWorkspaceFor(project);
        List<String> windowsPaths = Arrays.asList(
            "C:\\Users\\user\\project\\src\\file1.c",
            "C:\\Users\\user\\project\\src\\file2.c",
            "C:\\Users\\user\\project\\include\\header.h"
        );
        List<String> linuxPaths = Arrays.asList(
            "/home/user/project/src/file1.c",
            "/home/user/project/src/file2.c",
            "/home/user/project/include/header.h"
        );
        
        MappingFile mappingFile = new TestMappingFile(workspace, "");
        String windowsResult = mappingFile.findCommonPath(windowsPaths, "\\");
        String linuxResult = mappingFile.findCommonPath(linuxPaths, "/");
        
        assertThat(windowsResult).isEqualTo("C:\\Users\\user\\project");
        assertThat(linuxResult).isEqualTo("/home/user/project");
    }
    
    private FilePath create_temp_csv_file(FilePath workspace, String content) throws IOException, InterruptedException {
        FilePath csvFile = new FilePath(workspace, "test_mapping.csv");
        csvFile.write(content, "UTF-8");
        return csvFile;
    }
	
	// 테스트용 CSV 내용
	private static final String CSV_HEADER = ",Old Path,New Path,status";
	private static final String WINDOWS_SINGLE_ROOT_CSV_BEFORE_202412 = String.join("\n", CSV_HEADER,
			"1,C:\\Users\\user\\Desktop\\project\\src\\brake_controller.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\brake_controller.c,",
			"2,C:\\Users\\user\\Desktop\\project\\src\\communication.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\communication.c,",
			"3,C:\\Users\\user\\Desktop\\project\\src\\utils.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\utils.c,");

	private static final String WINDOWS_MULTI_ROOT_CSV_BEFORE_202412 = String.join("\n", CSV_HEADER,
			"1,C:\\Users\\user\\Desktop\\project\\src\\brake_controller.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\brake_controller.c,",
			"2,C:\\Users\\user\\Desktop\\project\\src\\communication.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\communication.c,",
			"3,D:\\lib_src\\utils.c,D:\\\\new\\\\lib_src\\utils.c,");

	private static final String WINDOWS_MULTI_ROOT_CSV_AFTER_202412 = String.join("\n", CSV_HEADER,
			"1,C:\\Users\\user\\Desktop\\project,C:\\Users\\user\\Desktop\\mapping_root,",
			"2,C:\\Users\\user\\Desktop\\project\\src\\brake_controller.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\brake_controller.c,",
			"3,C:\\Users\\user\\Desktop\\project\\src\\communication.c,C:\\Users\\user\\Desktop\\mapping_root\\src\\communication.c,",
			"4,D:\\lib_src,D:\\new\\lib_src,",
			"5,D:\\lib_src\\utils.c,D:\\new\\lib_src\\utils.c,");
	
	private static final String LINUX_SINGLE_ROOT_CSV_AFTER_202412 = String.join("\n", CSV_HEADER,
			"1,/home/user/project/src,/home/user/mapping_root/src,",
			"2,/home/user/project/src/brake_controller.c,/home/user/mapping_root/src/brake_controller.c,",
			"3,/home/user/project/src/communication.c,/home/user/mapping_root/src/communication.c,",
			"4,/home/user/project/src/utils.c,/home/user/mapping_root/src/utils.c,");
	
	/**
	 * 테스트용 MappingFile 클래스, 실제 파일 시스템에 쓰지 않도록 오버라이드
	 */
	private class TestMappingFile extends MappingFile {
		public TestMappingFile(FilePath workspace, String mappingFilePath) throws Exception {
			super(workspace, mappingFilePath);
		}
		
		@Override
		protected void initializeMappingFileSettings() throws IOException, InterruptedException {
			// do nothing, just override to prevent writing to file system
		}
	}
}
