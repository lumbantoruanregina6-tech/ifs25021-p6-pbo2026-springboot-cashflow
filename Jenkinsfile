pipeline {
    agent any
    stages {
        stage('Build & Test') { steps { sh './mvnw clean verify' } }   // Jacoco 100%
        stage('Trivy Scan')   { steps { echo 'TODO: trivy' } }
        stage('Package')      { steps { sh './mvnw clean package -Pproduction -DskipTests' } }
        stage('Publish')      { steps { echo 'TODO: publish' } }
        stage('Deploy')       { steps { echo 'TODO: deploy' } }
    }
}
