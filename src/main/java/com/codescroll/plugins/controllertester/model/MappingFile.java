package com.codescroll.plugins.controllertester.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.codehaus.plexus.util.FileUtils;
import org.jenkinsci.remoting.RoleChecker;

import hudson.FilePath;
import hudson.FilePath.FileCallable;
import hudson.remoting.VirtualChannel;

/**
 * 사용자가 입력한 매핑 파일을 파싱하고, 임시 경로에 파일을 복사해서 사용하도록 만든 모델
 */
public class MappingFile {
	
	private static final String PATH_MAPPING_FILE_ENCODING = "euc-kr";

	/**
	 * 원본 매핑 파일의 정보를 담음
	 */
	public class MappingFileInfo {
		private List<String> csvContents = new ArrayList<>();
		private List<String> originalSourceFiles = new ArrayList<>();

		protected MappingFileInfo(List<String> csvContents, List<String> originalSourceFiles) {
			this.csvContents = csvContents;
			this.originalSourceFiles = originalSourceFiles;
		}
		
		public List<String> getCsvContents() {
			return csvContents;
		}

		public List<String> getOriginalSourceFiles() {
			return originalSourceFiles;
		}
	}

	private static final String TEMP_MAPPING_FILE_PATH = "ct/temp/PathMappingFile.csv";
	private static final String TARGET_SOURCE_FILE_PATH = "ct/temp/root";

	private FilePath tempMappingFilePath;
	
	private FilePath targetSourceRoot;

	public MappingFile(FilePath workspace, String mappingFilePath) throws IOException, InterruptedException {
		if (!mappingFilePath.isBlank()) {
			this.tempMappingFilePath = new FilePath(workspace, TEMP_MAPPING_FILE_PATH);
			tempMappingFilePath.act(new CopyFileCallable(mappingFilePath));
			this.targetSourceRoot = new FilePath(workspace, TARGET_SOURCE_FILE_PATH);
			
			initializeMappingFileSettings();
		}
	}
	
	protected void initializeMappingFileSettings() throws IOException, InterruptedException {
		// csv 파일 파싱
		MappingFileInfo oldCsvContents = parseCsvFile(tempMappingFilePath);
		Entry<List<String>, List<String>> newCsvContents = replaceCsvContents(oldCsvContents);
		tempMappingFilePath.write(newCsvContents.getValue().stream().collect(Collectors.joining("\n")),
				PATH_MAPPING_FILE_ENCODING);

		/* ct/temp/root 경로로 사용자가 입력한 mapping file 경로의 루트 디렉터리를 전부 복사
		 * 이렇게 해서 소스 코드 포함하여 가져오기와 동일한 환경을 구성
		 */
		newCsvContents.getKey().forEach(originalSourceRoot -> {
			try {
				targetSourceRoot.act(new CopyFileCallable(originalSourceRoot));
			} catch (IOException | InterruptedException e) {
				throw new RuntimeException("Failed to copy original source root: " + originalSourceRoot, e);
			}
		});
	}
	
	protected MappingFileInfo parseCsvFile(FilePath csvFilePath) throws IOException, InterruptedException {
		try (InputStream is = csvFilePath.read();
				InputStreamReader ir = new InputStreamReader(is, Charset.forName(PATH_MAPPING_FILE_ENCODING));
				BufferedReader br = new BufferedReader(ir)) {
			List<String> csvContents = br.lines().collect(Collectors.<String>toList());
			List<String> originalSourceFiles = new ArrayList<>();
			
			// 새로운 경로를 보도록 mapping file 가져오기
			List<String> newCsvContents = new ArrayList<>();
			newCsvContents.add(csvContents.get(0));
			for (String line : csvContents.subList(1, csvContents.size())) {
				// 빈 컬럼도 포함하여 파싱
				String[] parts = line.split(",", -1);
				if (parts.length != 4) {
					// 인덱스, Old Path, New Path, Status
					throw new IllegalArgumentException("Invalid mapping file format: " + line);
				}
				
				// New Path 컬럼이 비어있으면 원본 경로 사용
				String newFilePath = parts[2].isBlank() ? parts[1].trim() : parts[2].trim();
				originalSourceFiles.add(newFilePath);
				
				newCsvContents.add(String.join(",", parts[0], parts[1], newFilePath, StringUtils.EMPTY));
			}
			return new MappingFileInfo(newCsvContents, originalSourceFiles);		
		}
	}
	
	/**
	 * @param oldMappingInfo
	 * @return Entry<List<FilePath>, List<String>> - 전체 소스 루트 경로와 새로운 csv 파일 내용
	 */
	protected Entry<List<String>, List<String>> replaceCsvContents(MappingFileInfo oldMappingInfo) {
        String pathSeperator = tempMappingFilePath.getRemote().startsWith("/") ? "/" : "\\\\"; // 경로 구분자 감지
        
        Collection<String> sourceRoots = extractCommonTopPath(oldMappingInfo.getOriginalSourceFiles().stream()
                .collect(Collectors.toList()))
				.values();
        
        List<String> newMappingFileContents = oldMappingInfo.getCsvContents().stream()
			    .map(str -> {
			    	String[] columns = str.split(",", -1);	// -1 옵션은 빈 문자열이 있는 컬럼도 포함시킴
			        
		            for (String userRootPath : sourceRoots) {
						columns[2] = columns[2]
								.replace(userRootPath, targetSourceRoot.getRemote())
								.replaceAll("[/\\\\]", pathSeperator);
		            }
			        
			        return String.join(",", columns);
			    })
			    .collect(Collectors.toList());
        
		return new HashMap.SimpleEntry<>(new ArrayList<>(sourceRoots), newMappingFileContents);
	}
	
	/**
     * 경로 리스트에서 공통 최상위 경로를 추출
     * 
     * @param paths 경로 문자열 리스트
     * @return Map<String, String> - key: 드라이브/루트, value: 공통 최상위 경로
     * @throws IllegalArgumentException 경로 리스트가 비어있거나 공통 경로가 없는 경우
     */
    protected Map<String, String> extractCommonTopPath(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            throw new IllegalArgumentException("Path list is empty.");
        }
        
        // 경로 구분자 감지
        String separator = paths.get(0).contains("\\") ? "\\" : "/";
        
        // 드라이브/루트별로 그룹화
        Map<String, List<String>> grouped = paths.stream()
            .collect(Collectors.groupingBy(path -> path.substring(0, 1).toUpperCase()));
        
        Map<String, String> result = new HashMap<>();
        
		for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
			String driveOrRoot = entry.getKey();
			List<String> pathsInGroup = entry.getValue();

			// 공통 경로 찾기
			String commonPath = findCommonPath(pathsInGroup, separator);
			if (commonPath.isEmpty()) {
				throw new IllegalArgumentException(
						String.format("Cannot find common path of '%s' from drive or root path.", driveOrRoot));
			}

			result.put(driveOrRoot, commonPath);
		}
        
        return result;
    }
    
    /**
     * 경로들에서 공통 경로 찾기
     */
    protected String findCommonPath(List<String> paths, String separator) {
        if (paths.size() == 1) {
            // 경로가 하나면 파일명 제거한 디렉토리 경로 반환
            String path = paths.get(0);
            int lastSep = path.lastIndexOf(separator);
            return lastSep > 0 ? path.substring(0, lastSep) : "";
        }
        
        // 각 경로를 구성 요소로 분할
        List<String[]> pathComponents = paths.stream()
            .map(path -> {
            	String targetPath = path;
            	if (targetPath.startsWith("/")) {
            		targetPath = targetPath.substring(1); // 리눅스 루트 경로의 경우 첫 문자 제거
            	}
            	return targetPath.split(Pattern.quote(separator));
            })
            .collect(Collectors.toList());
        
        // 공통 구성 요소 찾기
        List<String> commonComponents = new ArrayList<>();
        int minLength = pathComponents.stream()
            .mapToInt(components -> components.length)
            .min()
            .orElse(0);
        
		for (int i = 0; i < minLength; i++) {
			final int index = i; // final 변수로 복사
			String component = pathComponents.get(0)[index];
			boolean isCommon = pathComponents.stream()
					.allMatch(components -> index < components.length && components[index].equals(component));

			if (isCommon && !component.isEmpty()) {
				commonComponents.add(component);
			} else {
				break;
			}
		}
        
        String commonPath = String.join(separator, commonComponents);
		return separator.equals("/") ? "/" + commonPath : commonPath;
    }
	
	public FilePath getTargetSourceRoot() {
		return targetSourceRoot;
	}
	
	public FilePath getTempMappingFilePath() {
		return tempMappingFilePath;
	}
	
	/**
	 * local에 있는 파일 혹은 디렉터리를 젠킨스 워크스페이스로 복사하는 Callable 클래스
	 */
	private static class CopyFileCallable implements FileCallable<Void> {

		private static final long serialVersionUID = 3547465400448009742L;
		
		private String localPath;
		
		public CopyFileCallable(String localPath) {
			this.localPath = localPath;
		}

		@Override
		public Void invoke(File file, VirtualChannel channel) throws IOException, InterruptedException {
			File source = new File(localPath);
			if (source.isDirectory()) {
				Path sourceDir = source.toPath();
				Path targetDir = file.toPath();
				Files.walkFileTree(sourceDir, new SimpleFileVisitor<Path>() {
					@Override
					public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
						// 대상 디렉터리 경로 생성
						Path targetPath = targetDir.resolve(sourceDir.relativize(dir));
						if (!Files.exists(targetPath)) {
							Files.createDirectories(targetPath);
						}
						return FileVisitResult.CONTINUE;
					}

					@Override
					public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
						// 파일 복사
						Path targetPath = targetDir.resolve(sourceDir.relativize(file));
						Files.copy(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
						return FileVisitResult.CONTINUE;
					}
				});
			} else if (source.isFile()) {
				FileUtils.copyFile(source, file);
			} else {
				throw new IOException("Source file does not exist: " + localPath);
			}
			return null;
		}

		@Override
		public void checkRoles(RoleChecker checker) throws SecurityException {
			// do nothing
		}
	}
}
