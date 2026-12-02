pipeline {
    agent {
        node {
            label 'prod'
        }
    }
    tools{
        maven 'maven'
    }
    stages {
        stage('code') {
            steps {
                git branch: 'main', url: 'https://github.com/SayyadVazeer/Learn_ops.git'
                sh '''
                rm -rf Python/ Python_Redis/
                cp -r Java_SQL/* .
                '''
            }
        }
        stage('Build'){
            steps{
                sh 'mvn clean install'
            }
        }
        stage('CQA'){
            steps{
                withSonarQubeEnv('sonar') {
                    sh '''
                    mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=postapp -Dsonar.projectName='postapp'
                    '''
                }
            }
        }
        stage('gate'){
            steps{
                waitForQualityGate abortPipeline: true, credentialsId: 'sonar'
            }
        }
        stage('Artifact'){
            steps{
                script{
                    def pom = readMavenPom file: 'pom.xml'
                    nexusArtifactUploader (artifacts: [[artifactId: pom.artifactId , classifier: '', file: "target/${pom.artifactId}-${pom.version}.jar", type: 'jar']], credentialsId: 'nexus', groupId: pom.groupId , nexusUrl: '13.204.63.14:8081', nexusVersion: 'nexus3', protocol: 'http', repository: 'Jenkins', version: pom.version)
                }
            }
        }
        stage('Image'){
            steps{
                sh 'docker build -t sayyadvazeer/postboard:app .'
            }
        }
        stage('registry'){
            steps{
                script{
                    withDockerRegistry(credentialsId: 'dockerhub') {
                        sh 'docker push sayyadvazeer/postboard:app'
                    }
                }
            }
        }
        stage('deploy'){
            steps{
                sh 'docker stack deploy -c compose.yaml postboard'
            }
        }
    }
}
