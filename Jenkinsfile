pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        BASE_URL = 'http://localhost:3000'
        SELENIUM_URL = 'http://localhost:4444/wd/hub'
        APP_CONTAINER = 'mediashop-demo'
        APP_IMAGE = 'mediashop-demo:latest'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Install dependencies') {
            steps {
                sh 'npm install'
                sh 'mvn -version'
                sh 'java -version'
                sh 'docker --version'
                sh 'docker compose version'
            }
        }

        stage('Start test services') {
            steps {
                sh 'docker compose up -d selenium'
                sh '''
                  (npm start > app-test.log 2>&1 & echo $! > app-test.pid)
                  for i in $(seq 1 30); do
                    if curl -fsS "$BASE_URL/health" >/dev/null; then
                      echo "Test application is ready"
                      exit 0
                    fi
                    sleep 2
                  done
                  cat app-test.log
                  exit 1
                '''
            }
        }

        stage('Automated UI tests') {
            steps {
                dir('tests') {
                    sh 'mvn -B clean test'
                }
            }
            post {
                always {
                    junit testResults: 'tests/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Build Docker image') {
            steps {
                sh 'docker build -t "$APP_IMAGE" .'
            }
        }

        stage('Deploy locally') {
            steps {
                sh '''
                  docker rm -f "$APP_CONTAINER" >/dev/null 2>&1 || true
                  docker run -d --name "$APP_CONTAINER" --restart unless-stopped -p 8080:3000 "$APP_IMAGE"
                  for i in $(seq 1 20); do
                    if curl -fsS http://localhost:8080/health >/dev/null; then
                      echo "Deployment successful: http://localhost:8080"
                      exit 0
                    fi
                    sleep 2
                  done
                  docker logs "$APP_CONTAINER"
                  exit 1
                '''
            }
        }
    }

    post {
        always {
            sh '''
              if [ -f app-test.pid ]; then kill "$(cat app-test.pid)" >/dev/null 2>&1 || true; fi
              docker compose down --remove-orphans || true
            '''
            archiveArtifacts artifacts: 'app-test.log', allowEmptyArchive: true
        }
        success {
            echo 'Pipeline passed: tests reported and app deployed on port 8080.'
        }
        failure {
            echo 'Pipeline failed. Review console output and the Test Result report.'
        }
    }
}
