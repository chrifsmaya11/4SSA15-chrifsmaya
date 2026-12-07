pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        IMAGE = 'chrifsmaya/chrifsmaya-4ssa15-appgestiondesprojets'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-creds',
                    url: 'https://github.com/chrifsmaya11/4SSA15-chrifsmaya.git'
            }
        }

        stage('Build Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                                -Dtest='*ControllerTest' -Dsurefire.failIfNoSpecifiedTests=false \
                                -Dsonar.projectKey=4SSA15-chrifsmaya \
                                -Dsonar.projectName=4SSA15-chrifsmaya \
                                -Dsonar.host.url=$SONAR_HOST_URL \
                                -Dsonar.token=$SONAR_AUTH_TOKEN
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 3, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE:latest backend'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push $IMAGE:latest
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect projet-net >/dev/null 2>&1 || docker network create projet-net
                    docker rm -f mysql-projet || true
                    docker run -d --name mysql-projet --network projet-net \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=test_db \
                        -v mysql-projet-data:/var/lib/mysql \
                        mysql:8.0
                    echo "Attente de MySQL..."
                    for i in $(seq 1 30); do
                        docker exec mysql-projet mysql -h127.0.0.1 -uroot -proot -e "SELECT 1" >/dev/null 2>&1 && break
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                sh '''
                    docker stop appgestion-app || true
                    docker rm appgestion-app || true
                    docker pull $IMAGE:latest
                    docker run -d --name appgestion-app --network projet-net -p 8082:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql-projet:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $IMAGE:latest
                '''
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    sleep 25
                    docker ps
                    docker ps --filter "name=appgestion-app" --filter "status=running" | grep appgestion-app
                    docker logs appgestion-app --tail 40
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
