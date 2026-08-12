# CT Jenkins Plugin

Jenkins plugin for running [CT](https://www.suresofttech.com/product/product.php?bbs_page=11&catcode=10120000&page=&prdcode=2606240001&ptype=view&total_searchkey=CT) in CI/CD jobs. It automates CT project setup and test execution, then publishes CT test and structural-coverage results, including MC/DC coverage for ISO 26262-related workflows, for Jenkins Freestyle and Pipeline jobs.

CT is Suresofttech's dynamic code verification tool for C/C++ regression testing of mission-critical software. CT itself performs the test and coverage analysis; this plugin connects that work to Jenkins.

## Key capabilities

| Capability | Jenkins result |
| --- | --- |
| Run CT General and Team projects | Build logs, test reports, and artifacts |
| Synchronize source code from Git | Updated CT project source |
| Run CT tests and self-healing | Test and self-healing results |
| Publish CT coverage results | Coverage reports and trend data |
| Use AI-assisted test generation and self-healing | Generated test archives and AI result files |
| Run custom CT CLI commands | Command output in the build log |

## Compatibility

| Component | Requirement |
| --- | --- |
| Operating system | Windows or Linux with CT installed |
| Jenkins | 2.401.3 or later |
| Plugin 2.x | CT 2026.06 or later (current support line) |
| Plugin 1.x | CT 2025.12 or earlier (maintenance only) |
| Build output | Java 11 bytecode (the included CI uses JDK 17) |

Version-specific runtime feature requirements are documented in [RELEASE.md](RELEASE.md). They do not extend the current 2.x CT support line.

## Install

Install an HPI release file from **Manage Jenkins → Plugins → Advanced settings**. Restart Jenkins when prompted.

If an HPI release file is not provided, build one from source:

```bash
mvn clean package
```

The build creates an HPI file under `target/` for manual installation. The CT Jenkins Plugin is not yet distributed through the Jenkins Update Center.

## Configure a job

For job configuration, Pipeline use, report publishing, and workspace precautions, refer to the [CT Jenkins Plugin User Guide](https://www.manula.com/manuals/codescroll/controller-tester-user-guides/topic/jenkins-plugin).

## Safety-standard context

CT supports safety-critical software verification workflows. ISO 26262-related structural coverage, such as MC/DC, is one example. This plugin automates CT execution and publishes CT results in Jenkins.

The plugin makes no tool-qualification or certification claim. Compliance, qualification, and assessment remain the responsibility of the adopting project.

## Published results

The plugin can publish CT test reports, coverage reports, self-healing results, and ZIP archives of AI-generated tests to the Jenkins build.

## AI configuration

AI features require an AI service, model, and API key in **Manage Jenkins → System**. Plugin version 2.0.1 supports connections to:

- OpenAI
- Azure OpenAI
- Anthropic
- Google
- LiteLLM

API keys are stored as Jenkins secrets. Do not commit API keys, access tokens, or local assistant configuration files to this repository.

## Build and test

```bash
# Run the test suite
mvn test

# Start a local Jenkins instance for development
mvn hpi:run
```

## Support

For setup, usage, and troubleshooting, refer to the [CT Jenkins Plugin User Guide](https://www.manula.com/manuals/codescroll/controller-tester-user-guides/topic/jenkins-plugin).

## Credits

- The coverage reporting implementation incorporates code adapted from the [Jenkins JaCoCo Plugin](https://github.com/jenkinsci/jacoco-plugin).
- The test result display implementation incorporates code adapted from the [Jenkins JUnit Plugin](https://github.com/jenkinsci/junit-plugin).
- Original copyright and license notices remain applicable where provided in the included source files.

## License

This project is licensed under the [MIT License](LICENSE.md).
