pipeline {
  agent any
  options { timestamps(); disableConcurrentBuilds() }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Build and test') {
      steps {
        sh '''
          set -e
          for service in customer-service product-service order-service notification-service; do
            (cd "$service" && mvn -B clean verify)
          done
        '''
      }
    }
    stage('Build Docker images') { steps { sh 'docker compose build' } }
    stage('Deploy on main') {
      when { branch 'main' }
      steps { sh 'docker compose up -d' }
    }
  }
  post { always { junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml' } }
}
