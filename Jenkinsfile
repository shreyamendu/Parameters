pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    parameters {
        choice(
            name: 'SOURCE_BRANCH',
            choices: ['main', 'develop', 'release'],
            description: 'Select Git branch'
        )

        choice(
            name: 'MAVEN_GOAL',
            choices: ['package', 'verify'],
            description: 'Select Maven goal'
        )

        string(
            name: 'SONAR_PROJECT_KEY',
            defaultValue: 'payment-service',
            description: 'Enter SonarCloud project key',
            trim: true
        )

        booleanParam(
            name: 'RUN_SONAR',
            defaultValue: false,
            description: 'Run SonarCloud analysis'
        )

        booleanParam(
            name: 'UPLOAD_ARTIFACT',
            defaultValue: false,
            description: 'Upload JAR to JFrog'
        )
    }

    environment {
        GIT_URL = 'https://github.com/shreyamendu/Parameters'

        SONAR_HOST_URL = 'https://sonarcloud.io'
        SONAR_ORGANIZATION = 'shreyamendu'

        JFROG_URL = 'http://40.192.58.58:8082'
        JFROG_REPO = 'libs-snapshot-local'
    }

    stages {

        stage('Git Checkout') {
            steps {
                deleteDir()

                git branch: params.SOURCE_BRANCH,
                    url: env.GIT_URL
            }
        }

        stage('Maven Build') {
            steps {
                sh 'mvn -B clean "$MAVEN_GOAL"'
            }

            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Sonar Analysis') {
            when {
                expression { params.RUN_SONAR }
            }

            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonarcloud-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x

                        mvn -B sonar:sonar \
                            -Dsonar.projectKey="$SONAR_PROJECT_KEY" \
                            -Dsonar.organization="$SONAR_ORGANIZATION" \
                            -Dsonar.host.url="$SONAR_HOST_URL" \
                            -Dsonar.token="$SONAR_TOKEN" \
                            -Dsonar.scanner.skipJreProvisioning=false \
                            -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }

        stage('JFrog Upload') {
            when {
                expression {
                    params.UPLOAD_ARTIFACT && params.RUN_SONAR
                }
            }

            steps {
                withCredentials([
                    string(
                        credentialsId: 'jfrog-token',
                        variable: 'JFROG_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x

                        test -f target/payment-service.jar

                        curl --fail --silent --show-error \
                            -H "Authorization: Bearer $JFROG_TOKEN" \
                            --upload-file target/payment-service.jar \
                            "$JFROG_URL/artifactory/$JFROG_REPO/payment-service/$BUILD_NUMBER/payment-service.jar"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Build successful'
        }

        failure {
            echo 'Build failed'
        }

        always {
            echo "Build number: ${env.BUILD_NUMBER}"
        }
    }
}
