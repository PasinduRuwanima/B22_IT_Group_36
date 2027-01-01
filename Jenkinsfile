
// Area: COMMON - Shared Group 36 local Windows Jenkins pipeline (all modules + per-module filter)
pipeline {
  agent any

  options {
    timestamps()
    disableConcurrentBuilds()
    timeout(time: 45, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  parameters {
    choice(
      name: 'MODULE',
      choices: [
        'all-group',
        'plant',
        'category',
        'catalog_registration',
        'sales',
        'users_dashboard_health',
        'purchasing_account'
      ],
      description: 'Choose all-group (merged suite) or a single module tag'
    )
    choice(
      name: 'SUITE',
      choices: ['confirmed', 'functional', 'review', 'api', 'ui', 'all', 'setup'],
      description: 'Test suite slice to execute'
    )
    choice(
      name: 'PLANTED_BUGS',
      choices: ['on', 'off'],
      description: 'off sets TRAINING_BUGS=none; requires START_APP=true'
    )
    booleanParam(
      name: 'START_APP',
      defaultValue: true,
      description: 'Uncheck to run against a manually started local app on port 8080'
    )
    string(
      name: 'APP_JAR',
      defaultValue: 'C:\\qa-app\\qa-training-app.jar',
      description: 'Full local path to qa-training-app.jar (keep application.yml in the same folder)'
    )
  }

  environment {
    BASE_URL = 'http://localhost:8080'
    ADMIN_USER = 'admin'
    ADMIN_PASSWORD = credentials('qa-admin-password')
    CLIENT_USER = 'user'
    CLIENT_PASSWORD = credentials('qa-client-password')
    // Match your local application.yml schema (e.g. qa_training_app or qa_training_app_test)
    DB_URL = 'jdbc:mysql://localhost:3306/qa_training_app?serverTimezone=UTC'
    DB_USERNAME = 'qa_user'
    DB_PASSWORD = credentials('qa-db-password')
    HEADLESS = 'true'
    ALLOW_TEST_WRITES = 'true'
    PLAYWRIGHT_BROWSERS_PATH = 'C:\\pw-browsers'
  }

  stages {
    stage('Install') {
      steps {
        bat 'java -version && mvn -v'
        bat 'mvn test-compile'
        bat 'mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"'
        powershell '''
          $ErrorActionPreference = "Stop"
          if (Test-Path reports) { Remove-Item reports -Recurse -Force }
          if (Test-Path target\\allure-results) { Remove-Item target\\allure-results -Recurse -Force }
          New-Item reports -ItemType Directory | Out-Null
          if (Test-Path app.pid) { throw "Stale app.pid detected: verify and stop old process manually before retrying." }
        '''
      }
    }

    stage('Static checks') {
      steps {
        bat 'mvn test-compile'
        bat 'mvn test "-Dcucumber.execution.dry-run=true"'
        // Remove dry-run output so it is not published as real test evidence.
        powershell '''
          if (Test-Path reports) { Get-ChildItem reports | Remove-Item -Force -Recurse }
          if (Test-Path target\\allure-results) { Remove-Item target\\allure-results -Recurse -Force }
        '''
      }
    }

    stage('Start app') {
      when { expression { params.START_APP } }
      steps {
        withEnv([
          'JENKINS_NODE_COOKIE=dontKillMe',
          "TRAINING_BUGS=${params.PLANTED_BUGS == 'off' ? 'none' : ''}"
        ]) {
          powershell '''
            $ErrorActionPreference = "Stop"
            if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
              throw "Port 8080 is already occupied. Stop the running app or untick START_APP."
            }
            if (-not $env:TRAINING_BUGS) { Remove-Item Env:TRAINING_BUGS -ErrorAction SilentlyContinue }
            $jar = (Resolve-Path $env:APP_JAR).Path
            $app = Start-Process -FilePath "java" -ArgumentList "-jar", ('"' + $jar + '"') `
              -WorkingDirectory (Split-Path $jar) `
              -RedirectStandardOutput (Join-Path $pwd "app.log") `
              -RedirectStandardError (Join-Path $pwd "app-error.log") `
              -PassThru -WindowStyle Hidden
            $app.Id | Out-File -Encoding ascii app.pid
          '''
          script { env.APP_STARTED = 'true' }
        }
      }
    }

    stage('Health check') {
      steps {
        powershell '''
          $deadline = (Get-Date).AddMinutes(3)
          do {
            try {
              $h = Invoke-RestMethod "$env:BASE_URL/api/health" -TimeoutSec 5
              if ($h.data.status -eq "UP") { Write-Host "App is UP"; exit 0 }
            } catch { }
            Start-Sleep -Seconds 3
          } while ((Get-Date) -lt $deadline)
          throw "App is not UP; check MySQL, app.log, app-error.log, and port 8080."
        '''
      }
    }

    stage('Run tests') {
      steps {
        script {
          def suiteFilters = [
            confirmed : '@bug and not @review',
            functional: '@functional',
            review    : '@review',
            api       : '@api and not @review and not @setup',
            ui        : '@ui and not @review',
            all       : 'not @setup',
            setup     : '@setup'
          ]

          def tagExpr
          if (params.SUITE == 'setup') {
            tagExpr = '@setup'
          } else if (params.MODULE == 'all-group') {
            tagExpr = suiteFilters[params.SUITE]
          } else {
            tagExpr = "@${params.MODULE} and (${suiteFilters[params.SUITE]})"
          }

          echo "Executing Cucumber tags: ${tagExpr} (PLANTED_BUGS=${params.PLANTED_BUGS}, START_APP=${params.START_APP})"
          catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
            bat "mvn test \"-Dcucumber.filter.tags=${tagExpr}\""
          }
        }
      }
    }
  }

  post {
    always {
      script {
        if (params.START_APP && fileExists('app.pid') && env.APP_STARTED == 'true') {
          powershell '''
            $pidText = (Get-Content app.pid -ErrorAction SilentlyContinue | Select-Object -First 1)
            if ($pidText) {
              $process = Get-Process -Id ([int]$pidText) -ErrorAction SilentlyContinue
              if ($process -and $process.ProcessName -eq "java") {
                Stop-Process -Id $process.Id -Force
              }
            }
            Remove-Item app.pid -Force -ErrorAction SilentlyContinue
          '''
        }
      }
      archiveArtifacts artifacts: 'reports/**, app*.log', allowEmptyArchive: true
      junit testResults: 'reports/cucumber-junit.xml', allowEmptyResults: true
      publishHTML(target: [
        reportDir   : 'reports',
        reportFiles : 'cucumber-report.html',
        reportName  : 'Cucumber HTML Report',
        keepAll     : true,
        allowMissing: true
      ])
      script {
        if (fileExists('target/allure-results')) {
          allure([
            includeProperties: false,
            jdk              : '',
            properties       : [],
            reportBuildPolicy: 'ALWAYS',
            results          : [[path: 'target/allure-results']]
          ])
        }
      }
    }
  }
}
