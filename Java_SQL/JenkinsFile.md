pipeline{
    agent{
        node{
            label 'docker'
        }
    }
    tools{
        maven 'maven'
    }
    stages{
        stage('Code'){
            steps{
                git branch: 'main', url: 'https://github.com/SayyadVazeer/Learn_ops.git'
                sh'''
                rm -rf Python/ Python_Redis/
                cp -r Java_SQL/* .
                '''
            }
        }
        stage('build'){
            steps{
                sh 'mvn clean install'
            }
        }
        stage('CQA'){
            steps{
                withSonarQubeEnv('sonar') {
                        sh '''
                        mvn clean verify \
                        org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                        -Dsonar.projectKey=Jenkins \
                        -Dsonar.projectName=Jenkins
                        '''
                }
            }
        }
        stage('Gate'){
            steps{
                waitForQualityGate abortPipeline: false, credentialsId: 'Sonar'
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
        stage('Images'){
            steps{
                sh '''
                docker build -t appimage -f Docker-app/Dockerfile .
                docker build -t dbimage -f Docker-db/Dockerfile .
                '''
            }
        }
        stage('Trivy'){
            steps{
                sh 'trivy image appimage >> trivyapp.txt'
                sh 'trivy image dbimage >> trivydb.txt'
            }
        }
        stage('Rigistry'){
            steps{
                script{
                    withDockerRegistry(credentialsId: '83513bed-4b02-4fdc-9c14-9818dd1dea50'){
                        sh 'docker tag appimage sayyadvazeer/postboard:app'
                        sh 'docker tag dbimage sayyadvazeer/postboard:db'
                        sh 'docker push sayyadvazeer/postboard:app'
                        sh 'docker push sayyadvazeer/postboard:db'
                    }
                }
            }
        }
        stage('Stack'){
            steps{
                sh 'docker stack deploy postboard --compose-file=compose.yaml'
            }
        }
    }
}
