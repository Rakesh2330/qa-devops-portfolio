# QA + DevOps Portfolio: MediShop Demo

A small web application demonstrating a practical workflow:
- Node.js + Express demo app
- Java + Selenium WebDriver + TestNG automated UI tests
- Maven test execution and JUnit XML reports
- Jenkins pipeline with Git checkout, build, tests, reports, Docker build and deployment
- Docker Compose for a Selenium Chrome browser

## Architecture

GitHub → Jenkins → npm install/start → Selenium + TestNG tests → publish test reports → Docker build → run app container.

## Prerequisites

For local development:
- Node.js 20+
- Java 17+
- Maven 3.9+
- Docker Engine/Desktop with Docker Compose
- Git

For Jenkins:
- A Jenkins agent with Node.js 20, Java 17, Maven 3.9, Docker CLI and Docker Compose plugin available.
- The Jenkins agent user must be allowed to use Docker.
- Install Jenkins plugins: Pipeline, Git, JUnit (usually bundled), and optionally Timestamper.

## Run locally

1. Start the demo app:
   ```bash
   npm install
   npm start
   ```
2. In another terminal, start the Selenium Chrome browser:
   ```bash
   docker compose up -d selenium
   ```
3. Run the UI tests:
   ```bash
   cd tests
   mvn clean test
   ```
   Windows PowerShell example:
   ```powershell
   $env:BASE_URL="http://localhost:3000"
   $env:SELENIUM_URL="http://localhost:4444/wd/hub"
   mvn clean test
   ```
4. Open `http://localhost:3000`.

## Jenkins setup

1. Push this folder to a GitHub repository.
2. In Jenkins, create a **Pipeline** job.
3. Configure Pipeline → Definition: **Pipeline script from SCM**.
4. SCM: Git; Repository URL: your GitHub repository URL; Branch: `*/main`; Script Path: `Jenkinsfile`.
5. Configure a GitHub webhook or use Poll SCM. A webhook requires Jenkins to be reachable from GitHub.
6. Run **Build Now**.

The Jenkinsfile expects Node, npm, Java, Maven, Docker, and Docker Compose to be installed on the agent. It starts the app on port 3000 for testing and deploys the built container on port 8080 after tests pass. Ensure those ports are free.

## Test report

Jenkins publishes `tests/target/surefire-reports/TEST-*.xml` using the JUnit publisher. Open the build page → **Test Result** to see passed/failed tests.

## Deployment

After tests pass, Jenkins builds the app image and replaces the container named `mediashop-demo` on port 8080. On the Jenkins host, visit:
- Test app: `http://localhost:3000`
- Deployed app: `http://localhost:8080`

For a remote server, configure deployment over SSH or a cloud provider instead of exposing Jenkins' local host port.

## Important security notes

- This is a learning demo, not a production login system.
- The demo uses a hard-coded test account and does not store passwords.
- Do not expose Jenkins publicly without HTTPS, strong authentication, and restricted permissions.
- Never commit credentials or tokens to Git. Use Jenkins Credentials for secrets.
