pipeline {
    agent any

    tools {
        jdk 'JDK21'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        SERVICES = 'api-gateway cart-service config-server discovery-service inventory-service order-service payment-service user-service'
    }

    stages {
        stage('Verify tools') {
            steps {
                bat 'java -version'
                bat 'docker version'
            }
        }

        stage('Run Maven tests') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $services = $env:SERVICES -split ' '

                    foreach ($service in $services) {
                        Write-Host "Running tests for $service"
                        Push-Location $service
                        try {
                            & .\\mvnw.cmd --batch-mode test
                            if ($LASTEXITCODE -ne 0) {
                                throw "Tests failed for $service"
                            }
                        }
                        finally {
                            Pop-Location
                        }
                    }
                '''
            }
        }

        stage('Build Docker images') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $services = $env:SERVICES -split ' '

                    foreach ($service in $services) {
                        Write-Host "Building Docker image for $service"
                        docker build -t "shopnest-$service`:latest" ".\\$service"
                        if ($LASTEXITCODE -ne 0) {
                            throw "Docker build failed for $service"
                        }
                    }
                '''
            }
        }

        stage('Deploy to local Docker Compose') {
            when {
                branch 'main'
            }

            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'

                    docker compose --env-file "C:\\Users\\Ishit\\Desktop\\ShopNest\\.env" up -d --pull never

                    if ($LASTEXITCODE -ne 0) {
                        throw "Docker Compose deployment failed"
                    }

                    docker compose ps
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
        }
    }
}
