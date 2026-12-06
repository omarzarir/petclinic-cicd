pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        // Application is built with JDK 11 (Jenkins itself runs on Java 17)
        JAVA_HOME   = '/usr/lib/jvm/java-11-openjdk-amd64'
        PATH        = "${JAVA_HOME}/bin:${env.PATH}"
        APP_NAME    = 'petclinic'
        TOMCAT_PORT = '8081'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Validate Java Environment') {
            steps {
                sh '''
                    echo "JAVA_HOME=$JAVA_HOME"
                    java -version
                    mvn -version
                '''
            }
        }

        stage('Maven Clean') {
            steps {
                sh 'mvn -B clean'
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B compile'
            }
        }

        stage('Unit Tests') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package WAR') {
            steps {
                sh 'mvn -B package -DskipTests'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'target/*.war', fingerprint: true
            }
        }

        stage('Deploy to Tomcat') {
            steps {
                // Credentials are stored in Jenkins (ID: tomcat-deployer), never in the repository
                withCredentials([usernamePassword(credentialsId: 'tomcat-deployer',
                                                  usernameVariable: 'TOMCAT_USER',
                                                  passwordVariable: 'TOMCAT_PASS')]) {
                    sh '''
                        curl --fail --silent --show-error \
                             -u "$TOMCAT_USER:$TOMCAT_PASS" \
                             -T target/${APP_NAME}.war \
                             "http://localhost:${TOMCAT_PORT}/manager/text/deploy?path=/${APP_NAME}&update=true"
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    for i in $(seq 1 20); do
                        code=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:${TOMCAT_PORT}/${APP_NAME}/ || true)
                        echo "Attempt $i: HTTP $code"
                        if [ "$code" = "200" ]; then
                            echo "Deployment verified"
                            exit 0
                        fi
                        sleep 5
                    done
                    echo "Deployment verification failed"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: http://<EC2-PUBLIC-DNS>:${TOMCAT_PORT}/${APP_NAME} is live."
        }
        failure {
            echo 'FAILED: check the stage that turned red in the console output.'
        }
        always {
            cleanWs(deleteDirs: false, notFailBuild: true)
        }
    }
}