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

        stage
