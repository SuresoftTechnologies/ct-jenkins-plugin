# controller-tester-plugin

## Introduction

Continuously apply new source code to existing CT projects to perform regression testing and accumulate execution results.

This plugin contains [ct-coverage plugin](https://github.com/SuresoftTechnologies/ct-coverage.git).

## Before you start

Prepare the following things

1. Windows environment with Controller Tester installed
2. Jenkins
3. controller-tester-plugin.hpi file

## How to install

		mvn clean package
This command creates controller-tester.hpi file under the "target" folder.
Go to Jenkins > Manage Jenkins > Plugins > Advanced settings > Deploy Plugin and deploy the file.

## Usage

Once you install the .hpi file of this plug-in on Jenkins, you are ready to run CT on Jenkins.

Create a freestyle project and add the "Controller Tester" option on build environment setting. 

Enter the information needed to run CT in the job configuration page. This setting can also be configured in the Jenkins system configuration page. You can use the information at any time configuring a job.

Add the "Controller Tester" option to the build step, and enter project information and test information.

After Setting up the job, click the build button to execute CT.

Check the test and coverage results on the job main screen.

Also check reports generated as a result of the test. They are stored in Jenkins Artifacts section.

## Troubleshooting

Refer to [this document](docs/troubleshooting.adoc).

## LICENSE

Licensed under MIT, see [LICENSE](LICENSE.md)