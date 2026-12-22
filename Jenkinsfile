pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timestamps()
    }

    triggers {
        githubPush()
    }

    parameters {
        booleanParam(name: 'ENFORCE_QUALITY_GATE', defaultValue: false,
            description: 'Bloquer le déploiement si le Quality Gate SonarQube échoue.')
    }

    stages {
        stage('Cloner le depot') {
            steps {
                checkout scm
            }
        }

        stage('Build and SonarQube Analysis') {
            parallel {
                stage('Car Service') {
                    stages {
                        stage('Build Car Service') {
                            steps {
                                dir('car') {
                                    bat 'mvn -B clean verify'
                                }
                            }
                        }
                        stage('SonarQube Analysis Car Service') {
                            steps {
                                dir('car') {
                                    withSonarQubeEnv('SonarQube-Car') {
                                        bat "mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar -Dsonar.projectKey=car -Dsonar.projectName=car -Dsonar.qualitygate.wait=${params.ENFORCE_QUALITY_GATE}"
                                    }
                                }
                            }
                        }
                    }
                }

                stage('Client Service') {
                    stages {
                        stage('Build Client Service') {
                            steps {
                                dir('client') {
                                    bat 'mvn -B clean verify'
                                }
                            }
                        }
                        stage('SonarQube Analysis Client Service') {
                            steps {
                                dir('client') {
                                    withSonarQubeEnv('SonarQube-Client') {
                                        bat "mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar -Dsonar.projectKey=client -Dsonar.projectName=client -Dsonar.qualitygate.wait=${params.ENFORCE_QUALITY_GATE}"
                                    }
                                }
                            }
                        }
                    }
                }

                stage('Gateway Service') {
                    steps {
                        dir('gateway') {
                            bat 'mvn -B clean verify'
                        }
                    }
                }

                stage('Eureka Server') {
                    steps {
                        dir('server_eureka') {
                            bat 'mvn -B clean verify'
                        }
                    }
                }
            }
        }

        stage('Docker Compose') {
            steps {
                dir('deploy') {
                    bat 'docker version'
                    bat 'docker compose config --quiet'
                    bat 'docker compose up -d --build'
                    bat 'docker compose ps'
                }
            }
        }

        stage('Verification API') {
            steps {
                bat 'powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass -File scripts\\smoke-test.ps1'
            }
        }
    }

    post {
        always {
            junit testResults: '**/target/surefire-reports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: '**/target/site/jacoco/jacoco.xml', allowEmptyArchive: true
        }
        success {
            archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
            echo 'Microservices deployes et API accessibles.'
        }
        failure {
            dir('deploy') {
                bat(returnStatus: true, script: 'docker compose logs --tail 60')
            }
            echo 'Echec : consulter Console Output.'
        }
    }
}
