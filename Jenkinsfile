pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    credentialsId: 'github-creds',
                    url: 'https://github.com/chrifsmaya11/spring-boot-devops.git'
            }
        }

        stage('Build Maven') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t backend-app:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker tag backend-app:latest chrifsmaya/backend-app:latest
                        docker push chrifsmaya/backend-app:latest
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect devops-net >/dev/null 2>&1 || docker network create devops-net
                    docker rm -f mysql || true
                    docker run -d --name mysql --network devops-net \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=test_db \
                        -v mysql-data:/var/lib/mysql \
                        mysql:8.0
                    echo "Attente de MySQL..."
                    for i in $(seq 1 30); do
                        docker exec mysql mysql -h127.0.0.1 -uroot -proot -e "SELECT 1" >/dev/null 2>&1 && break
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true
                    docker pull chrifsmaya/backend-app:latest
                    docker run -d --name backend-app --network devops-net -p 8081:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        chrifsmaya/backend-app:latest
                '''
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    sleep 25
                    docker ps
                    docker ps --filter "name=backend-app" --filter "status=running" | grep backend-app
                    docker logs backend-app --tail 40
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
