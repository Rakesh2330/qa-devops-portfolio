pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        BASE_URL = 'http://host.docker.internal:3000'
        SELENIUM_URL = 'http://localhost:4444/wd/hub'
        APP_CONTAINER = 'mediashop-demo'
        TEST_CONTAINER = 'mediashop-test'
        APP_IMAGE = 'mediashop-demo:latest'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify Docker Compose') {
            steps {
                bat '''
                    whoami
                    "C:\\Users\\Techbuild Hub\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker-compose.exe" version
                    docker info
                '''
            }
        }

        stage('Verify tools and install dependencies') {
            steps {
                bat 'npm install'
                bat 'mvn -version'
                bat 'java -version'
                bat 'docker --version'
                bat '"C:\\Users\\Techbuild Hub\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker-compose.exe" version'
            }
        }

        stage('Start test services') {
            steps {
                bat '"C:\\Users\\Techbuild Hub\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker-compose.exe" up -d selenium'
                bat 'docker build -t %APP_IMAGE% .'
                bat 'docker rm -f %TEST_CONTAINER% 2>NUL || exit /b 0'
                bat 'docker run -d --name %TEST_CONTAINER% -p 3000:3000 %APP_IMAGE%'
                bat '''powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $ready=$false; for($i=0;$i -lt 30;$i++){ try { $r=Invoke-WebRequest -UseBasicParsing http://localhost:3000/health -TimeoutSec 2; if($r.StatusCode -eq 200){$ready=$true;break} } catch {}; Start-Sleep -Seconds 2 }; if(-not $ready){docker logs mediashop-test; exit 1}"'''
            }
        }

        stage('Automated UI tests') {
            steps {
                dir('tests') {
                    bat 'mvn -B clean test -DbaseUrl="%BASE_URL%" -DseleniumUrl="%SELENIUM_URL%"'
                }
            }
            post {
                always {
                    junit testResults: 'tests/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Deploy locally') {
            steps {
                bat 'docker rm -f %APP_CONTAINER% 2>NUL || exit /b 0'
                bat 'docker run -d --name %APP_CONTAINER% --restart unless-stopped -p 8080:3000 %APP_IMAGE%'
                bat '''powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $ready=$false; for($i=0;$i -lt 20;$i++){ try { $r=Invoke-WebRequest -UseBasicParsing http://localhost:8080/health -TimeoutSec 2; if($r.StatusCode -eq 200){$ready=$true;break} } catch {}; Start-Sleep -Seconds 2 }; if(-not $ready){docker logs mediashop-demo; exit 1}; Write-Output 'Deployment successful: http://localhost:8080'"'''
            }
        }
    }

    post {
        always {
            bat 'docker rm -f %TEST_CONTAINER% 2>NUL || exit /b 0'
            bat '"C:\\Users\\Techbuild Hub\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker-compose.exe" down || exit /b 0'
        }
        success {
            echo 'Pipeline passed: UI tests reported and app deployed on port 8080.'
        }
        failure {
            echo 'Pipeline failed. Review the console output and Test Result report.'
        }
    }
}
