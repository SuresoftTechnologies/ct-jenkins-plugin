package com.codescroll.plugins.controllertester.model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Collections;
import java.util.List;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.codescroll.plugins.controllertester.CTProject;
import com.codescroll.plugins.controllertester.Command;
import com.codescroll.plugins.controllertester.PathProvider;
import com.codescroll.plugins.controllertester.util.Const;
import com.codescroll.plugins.controllertester.util.PathFinder;

import hudson.FilePath;
import hudson.util.ArgumentListBuilder;

public class GeneralProject extends CTProject {

	private static final String PROJECT_NAME = "PROJECT_NAME";
	private PathProvider pathProvider;
	
	public GeneralProject(PathProvider pathProvider, String localProjectPath) throws IOException, InterruptedException {
		this.pathProvider = pathProvider;
		FilePath tempProjectPath = pathProvider.getTempProjectPath();
		copyProject(tempProjectPath, localProjectPath);
		this.projectName = getProjectNameFromCtMacro();
	}
	
	@Override
	public Command getImportProjectCommand() {
		return new Command() {
			
			@Override
			public String getErrorMessage() {
				return "Failed to import project";
			}
			
			@Override
			public ArgumentListBuilder getCommand() {
				ArgumentListBuilder cmd = pathProvider.getCommandBuilder();
				cmd.add(Const.CMD_IMPORT, Const.CMD_O);

				String pathOption = pathProvider.getTempProjectPath().getRemote();
				String finalOption = String.join(Const.BLANK, 
						Const.CMD_PATH, wrapSingleQuote(pathOption), 
						Const.CMD_INCLUDE_SRC, 
						Const.CMD_INCLUDE_TCH);

				cmd.addQuoted(finalOption);

				return cmd;
			}
		};
	}
	
	@Override
	public List<FilePath> getImportedSourceFiles() {
		try {
			FilePath importedSourcePath = pathProvider.getImportedSourcePath();
			return PathFinder.findSourceFilesIn(importedSourcePath);
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		}
		
		return Collections.emptyList();
	}
	
	private void copyProject(FilePath tempProjectPath, String localProjectPath) throws IOException, InterruptedException {
		FilePath resolvedLocalProjectPath = new FilePath(new File(localProjectPath));
		resolvedLocalProjectPath.copyRecursiveTo(tempProjectPath);
	}
	
	private String getProjectNameFromCtMacro() {
		String parsedName = Const.EMPTY;
		
		// json parser
		JSONParser parser = new JSONParser();
		FilePath macroFilePath = pathProvider.getCtMacroFilePath();
		
		try (InputStream reader = macroFilePath.read()){
			Reader fileReader = new InputStreamReader(reader);
			JSONObject json = (JSONObject) parser.parse(fileReader);
			parsedName = (String) json.get(PROJECT_NAME);
			
		} catch (IOException | ParseException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
			Thread.currentThread().interrupt();
		} 
		
		return parsedName;
	}
}
