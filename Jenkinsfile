pipeline {

    agent any

    options {
        skipDefaultCheckout(true)
        skipStagesAfterUnstable()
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
            description: 'Enter Sonar project key',
            trim: true
        )

        booleanParam(
            name: 'RUN_SONAR',
            defaultValue: false,
            description: 'Run Sonar analysis'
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

        JFROG_URL = 'http://18.61.172.92:8082/artifactory'

        JFROG_REPO = 'libs-snapshot-local'
    }

    stages {

        stage('Git Checkout') {

            steps {

                deleteDir()

                git branch: params.SOURCE_BRANCH,
                    credentialsId: 'github-creds',
                    url: env.GIT_URL
            }
        }

        stage('Maven Build') {

            steps {

                sh 'mvn -B clean "$MAVEN_GOAL"'
            }

            post {

                always {

                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Sonar Analysis') {

            when {
                expression { params.RUN_SONAR }
            }

            environment {

                SONAR_TOKEN = credentials('sonarcloud-token')
            }

            steps {

                sh '''
                    mvn -B sonar:sonar \
                    -Dsonar.projectKey="$SONAR_PROJECT_KEY" \
                    -Dsonar.host.url="$SONAR_HOST_URL" \
                    -Dsonar.organization="$SONAR_ORGANIZATION"
                '''
            }
        }

        stage('JFrog Upload') {

            when {
                expression {
                    params.UPLOAD_ARTIFACT &&
                    params.RUN_SONAR
                }
            }

            environment {
                JFROG_TOKEN = credentials('variableJfrog')
            }

            steps {

                sh '''
                    set +x

                    UPLOAD_URL="$JFROG_URL/$JFROG_REPO/payment-service/$BUILD_NUMBER/payment-service.jar"

                    echo "Uploading to: $UPLOAD_URL"

                    curl --fail-with-body --show-error \
                    -u "$JFROG_TOKEN" \
                    --upload-file target/payment-service.jar \
                    --url "$UPLOAD_URL"
                '''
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
