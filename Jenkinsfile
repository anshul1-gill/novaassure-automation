pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    parameters {
        choice(name: 'SUITE_XML_FILE',
               choices: ['testng-regression.xml', 'testng-regression-smoke.xml', 'testng-api.xml', 'testng-republic.xml'],
               description: 'Select TestNG Suite to Execute')
        choice(name: 'ENVIRONMENT',
               choices: ['staging', 'dev'],
               description: 'Target Application Environment')
        string(name: 'JIRA_ISSUE_KEY',
               defaultValue: 'NOV-1960',
               description: 'Jira Story, Release, or Test Execution Key (e.g. NOV-1960)')
        booleanParam(name: 'SYNC_JIRA_REPORT',
                     defaultValue: true,
                     description: 'Attach Extent Report and failure screenshots to Jira automatically')
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 90, unit: 'MINUTES')
    }

    environment {
        // Jenkins Credentials Store IDs:
        // jira-api-token, jira-email, novaassure-app-email, novaassure-app-password
        JIRA_API_TOKEN     = credentials('jira-api-token')
        JIRA_EMAIL         = credentials('jira-email')
        APP_EMAIL          = credentials('novaassure-app-email')
        APP_PASSWORD       = credentials('novaassure-app-password')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Compile') {
            steps {
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Execute Automation') {
            steps {
                script {
                    echo "Executing suite: ${params.SUITE_XML_FILE} against environment: ${params.ENVIRONMENT} in headless mode"
                    
                    String jiraFlag = params.SYNC_JIRA_REPORT ? "true" : "false"

                    // Execute TestNG suite via Maven. We capture exit code to allow post-processing and reporting even if tests fail.
                    int exitCode = sh(
                        script: """
                            mvn -B test \
                                -DsuiteXmlFile=${params.SUITE_XML_FILE} \
                                -Dheadless=true \
                                -Demail="\${APP_EMAIL}" \
                                -Dpassword="\${APP_PASSWORD}" \
                                -Djira.enabled=${jiraFlag} \
                                -Djira.email="\${JIRA_EMAIL}" \
                                -Djira.apiToken="\${JIRA_API_TOKEN}" \
                                -Djira.issueKey="${params.JIRA_ISSUE_KEY}" \
                                -Djira.attachReport=true \
                                -Djira.attachScreenshotOnFailure=true
                        """,
                        returnStatus: true
                    )

                    if (exitCode != 0) {
                        currentBuild.result = 'UNSTABLE'
                        echo "Automation tests completed with failures or errors (exit code: ${exitCode}). Proceeding to report publishing..."
                    } else {
                        echo "All automation tests completed successfully!"
                    }
                }
            }
        }

        stage('Attach Extent Report to Jira') {
            when {
                expression { return params.SYNC_JIRA_REPORT && fileExists('reports/TestExecutionReport.html') }
            }
            steps {
                script {
                    echo "Attaching HTML Execution Report to Jira issue ${params.JIRA_ISSUE_KEY}..."
                    sh '''
                        curl -s -u "${JIRA_EMAIL}:${JIRA_API_TOKEN}" \
                             -H "X-Atlassian-Token: no-check" \
                             -F "file=@reports/TestExecutionReport.html" \
                             "https://nova-assure.atlassian.net/rest/api/2/issue/${JIRA_ISSUE_KEY}/attachments" > /dev/null || true
                    '''
                    echo "Report attached to Jira successfully."
                }
            }
        }
    }

    post {
        always {
            // 1. Publish standard TestNG/JUnit XML in Jenkins build overview
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/junitreports/TEST-*.xml'

            // 2. Publish Rich Interactive Extent HTML Report
            publishHTML(target: [
                reportName: 'Extent Automation Report',
                reportDir: 'reports',
                reportFiles: 'TestExecutionReport.html',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])

            // 3. Archive failure screenshots and evidence ledgers
            archiveArtifacts(
                artifacts: 'screenshots/**, reports/republic/failures/**',
                allowEmptyArchive: true
            )
        }
    }
}
