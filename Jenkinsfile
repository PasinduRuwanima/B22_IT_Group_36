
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
      choices: ['all', 'confirmed', 'api', 'ui', 'review', 'functional', 'setup'],
      description: 'Test suite slice to execute (all = every non-setup scenario in the selected module)'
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
          if (Test-Path app.pid) {
            $oldPid = (Get-Content app.pid -ErrorAction SilentlyContinue | Select-Object -First 1)
            if ($oldPid -and (Get-Process -Id ([int]$oldPid.Trim()) -ErrorAction SilentlyContinue)) {
              throw "Stale app.pid (PID $oldPid) is still running: stop it manually before retrying."
            }
            Remove-Item app.pid, start-app.cmd -Force -ErrorAction SilentlyContinue
          }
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
          "APP_JAR=${params.APP_JAR ?: 'C:\\qa-app\\qa-training-app.jar'}",
          "TRAINING_BUGS=${(params.PLANTED_BUGS ?: 'on') == 'off' ? 'none' : ''}"
        ]) {
          powershell '''
            $ErrorActionPreference = "Stop"
            if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
              throw "Port 8080 is already occupied. Stop the running app or untick START_APP."
            }
            $jar = (Resolve-Path $env:APP_JAR).Path
            $ws = (Get-Location).Path
            $logOut = Join-Path $ws "app.log"
            $logErr = Join-Path $ws "app-error.log"
            $launcher = Join-Path $ws "start-app.cmd"
            $javaExe = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\\java.exe"))) {
              Join-Path $env:JAVA_HOME "bin\\java.exe"
            } else {
              "java"
            }

            $lines = @('@echo off')
            if ($env:TRAINING_BUGS) {
              $lines += ('set "TRAINING_BUGS=' + $env:TRAINING_BUGS + '"')
            } else {
              $lines += 'set "TRAINING_BUGS="'
            }
            $lines += ('"' + $javaExe + '" -jar "' + $jar + '" > "' + $logOut + '" 2> "' + $logErr + '"')
            Set-Content -Path $launcher -Value $lines -Encoding ASCII

            # Launch detached via WMI so Jenkins durable-task does not wait on inherited stdio handles.
            $proc = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
              CommandLine      = ('cmd.exe /c "' + $launcher + '"')
              CurrentDirectory = (Split-Path $jar)
            }
            if ($proc.ReturnValue -ne 0) {
              throw "Failed to start QA Training App (Win32_Process.Create ReturnValue=$($proc.ReturnValue))"
            }
            $proc.ProcessId | Out-File -Encoding ascii app.pid
            Write-Host "Launched QA Training App detached (PID=$($proc.ProcessId))"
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

          def selectedModule = params.MODULE ?: 'all-group'
          def selectedSuite = params.SUITE ?: 'all'
          def plantedBugs = params.PLANTED_BUGS ?: 'on'

          def tagExpr
          if (selectedSuite == 'setup') {
            tagExpr = '@setup'
          } else if (selectedModule == 'all-group') {
            tagExpr = suiteFilters[selectedSuite]
          } else {
            tagExpr = "@${selectedModule} and (${suiteFilters[selectedSuite]})"
          }

          echo "Executing Cucumber tags: ${tagExpr} (PLANTED_BUGS=${plantedBugs}, START_APP=${params.START_APP})"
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
              $pidNum = [int]$pidText.Trim()
              & taskkill /F /T /PID $pidNum 2>$null | Out-Null
            }
            Remove-Item app.pid, start-app.cmd -Force -ErrorAction SilentlyContinue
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
            configPath       : 'allurerc.json',
            results          : [[path: 'target/allure-results']]
          ])
        }
      }
    }
  }
}
