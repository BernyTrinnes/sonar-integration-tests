import org.jenkinsci.plugins.pipeline.modeldefinition.Utils

properties([
    buildDiscarder(logRotator(numToKeepStr: '10')),
    disableConcurrentBuilds()
])

def pipelineException = null
def failureResult = { Throwable exception ->
    exception.getClass().getName().endsWith('FlowInterruptedException') ? 'ABORTED' : 'FAILURE'
}

timestamps {
    try {
        node {
            maskPasswords {
                def mavenBuildOptions = '-U -e -Dsurefire.useFile=false -Dfailsafe.useFile=false -Djava.awt.headless=true'
                def mavenJvmOptions = '-Xss512K -Xms512M -Xmx1G'
                def runStage = { String stageName, Closure stageBody ->
                    try {
                        stage(stageName) {
                            if (currentBuild.currentResult != 'SUCCESS') {
                                Utils.markStageSkippedForConditional(stageName)
                            } else {
                                stageBody()
                            }
                        }
                    } catch (Throwable exception) {
                        if (pipelineException == null) {
                            pipelineException = exception
                            currentBuild.result = failureResult(exception)
                        } else {
                            echo "Stage '${stageName}' failed after an earlier pipeline failure: ${exception}"
                        }
                    }
                }

                runStage('GitHub checkout') {
                    deleteDir()
                    checkout scm
                }

                runStage('CI: Maven build, tests') {
                    timeout(time: 15, unit: 'MINUTES') {
                        withMaven(maven: 'Maven3', jdk: 'JDK-25', mavenOpts: mavenJvmOptions,
                            publisherStrategy: 'EXPLICIT') {
                            sh label: 'Execute Maven goal(s)', script: "mvn ${mavenBuildOptions} -B -ntp clean install -Pintegration-tests"
                        }
                    }
                }

                runStage('CI: Record coverage') {
                    timeout(time: 15, unit: 'MINUTES') {
                        withMaven(maven: 'Maven3', jdk: 'JDK-25', mavenOpts: mavenJvmOptions,
                            publisherStrategy: 'EXPLICIT') {
                            sh label: 'Execute Maven goal(s)', script: "mvn ${mavenBuildOptions} -B -ntp verify -Pcoverage"
                        }
                        recordCoverage tools: [[parser: 'JACOCO', pattern: 'target/jacoco.xml']],
                            sourceDirectories: [
                                [path: 'module-common/src/main/java'],
                                [path: 'module-backend/rest-impl/src/main/java'],
                                [path: 'module-frontend/rest-impl/src/main/java']
                            ]
                    }
                }

                runStage('CI: Analysis') {
                    lock(resource: 'SonarQube') {
                        timeout(time: 15, unit: 'MINUTES') {
                            withSonarQubeEnv('microdots SonarQube') {
                                withMaven(maven: 'Maven3', jdk: 'JDK-25', mavenOpts: mavenJvmOptions,
                                    publisherStrategy: 'EXPLICIT') {
                                    sh label: 'Execute Maven goal(s)', script: "mvn ${mavenBuildOptions} -B -ntp sonar:sonar -Pcoverage \"-Dsonar.java.jdkHome=\$JAVA_HOME\""
                                }
                            }
                        }
                    }
                }

                runStage('CI: Analysis Quality Gate') {
                    timeout(time: 30, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: true
                    }
                }

                runStage('CI: Record build results') {
                    junit allowEmptyResults: true, testResults: '**/target/*-reports/TEST-*.xml'
                    recordIssues enabledForFailure: true, tool: mavenConsole(), filters: [
                        excludeMessage('.*JAR will be empty - no content was marked for inclusion!.*'),
                        excludeMessage('.*Picked up JAVA_TOOL_OPTIONS:.*')
                    ]
                    recordIssues enabledForFailure: true, tools: [
                        java(),
                        taskScanner(includePattern: '**/*.java', highTags: 'FIXME', normalTags: 'TODO', lowTags: 'XXX')
                    ]
                }
            }
        }
    } catch (Throwable exception) {
        if (pipelineException == null) {
            pipelineException = exception
            currentBuild.result = failureResult(exception)
        }
    } finally {
        def resultBeforeNotification = currentBuild.currentResult
        try {
            timeout(time: 3, unit: 'MINUTES') {
                def recipientProviders = [requestor(), developers(), culprits(),
                    brokenBuildSuspects(), brokenTestsSuspects()]
                String to = '$DEFAULT_RECIPIENTS'
                if (recipientProviders.isEmpty()) {
                    to += ',' + sh(returnStdout: true, script: 'git log -n -1 --pretty=format:%ae')
                }
                emailext(to: to, recipientProviders: recipientProviders, replyTo: '$DEFAULT_REPLYTO',
                    subject: "[${resultBeforeNotification}] \$DEFAULT_SUBJECT",
                    body: "Build result: ${resultBeforeNotification}\nBuild URL: ${env.BUILD_URL}\n\n\$DEFAULT_CONTENT",
                    attachLog: true, compressLog: true)
            }
        } catch (Throwable notificationException) {
            echo 'Exception occurred while sending the notification email.'
            echo notificationException.toString()
        } finally {
            currentBuild.result = resultBeforeNotification
        }
    }

    if (pipelineException != null) {
        throw pipelineException
    }
}
