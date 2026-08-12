# CT Jenkins Plugin Development Guide

This document gives AI assistants and contributors the repository rules needed to change the CT Jenkins Plugin safely.

## Build and test

```bash
mvn test
mvn clean package
mvn hpi:run
```

- Build target: Java 11
- Jenkins baseline: 2.401.3
- Package type: HPI

## Architecture

The plugin runs the CT CLI from Jenkins.

1. `CTBuildWrapper` prepares the CT path, license data, and optional AI-server configuration.
2. `CTDefaultBuilder` runs the standard flow: project setup, optional source synchronization, test execution, optional AI execution, and report generation.
3. `CTCommandBuilder` is the separate build step for custom CT CLI commands.

Coverage reports are handled by `CTPublisher`; test-result reports are handled by `CTTestResultArchiver`.

## Rules that must not be missed

- CT CLI commands execute from the CT installation directory, not from the Jenkins workspace.
- The build wrapper recreates the Jenkins workspace. Do not add logic that expects previous workspace files to remain.
- Source synchronization requires CT 2024.12 or later. AI test generation and AI self-healing require CT 2025.12 or later.
- Freestyle projects receive report publishers automatically. Pipeline jobs must configure publishers explicitly.
- Keep OS command handling in `Command.getBaseCommandBuilder()`: Linux uses `./csc`; Windows uses `cmd.exe /C csc`.

## AI configuration and secrets

- The Jenkins UI may use the product label **ALIRA AI**. The supported server configurations are OpenAI, Azure OpenAI, Anthropic, Google, and LiteLLM.
- Store API keys with Jenkins `Secret`; never add a key, token, or real internal endpoint to code, tests, documentation, or local configuration.
- AI result files use the `.ctson` extension and contain JSON.

## Change checklist

- Keep `config.jelly` and matching `.properties` / `_ko.properties` resources in sync when changing Jenkins UI.
- Add or update tests for command construction and version-dependent behavior.
- Run the focused test first, then `mvn test` when the change affects shared behavior.
- Keep README statements consistent with `pom.xml`, supported CT versions, and the implementation.
