pipeline {
    agent any

    parameters {
        string(
            name: 'SERVER_IP',
            defaultValue: '3.237.6.29',
            description: 'EC2 public IP'
        )
    }

    environment {
        SSH_KEY64 = credentials('SSH_KEY64')
    }

    stages {
        stage('Configure SSH') {
            steps {
                sh '''
                mkdir -p ~/.ssh
                chmod 700 ~/.ssh
                printf "Host *\n\tStrictHostKeyChecking no\n\n" > ~/.ssh/config  
                cat ~/.ssh/config   #to verify
                touch ~/.ssh/known_hosts
                chmod 600 ~/.ssh/known_hosts
                '''
            }
        }

        stage('Prepare SSH Key') {
            steps {
                sh """
                touch mykey.pem
                echo "$SSH_KEY64" | base64 -d > mykey.pem && chmod 400 mykey.pem
                ssh-keygen -R ${params.SERVER_IP} 
                """
            }
        }

        stage('Deploy') {
            steps {
                sh """
                ssh -i mykey.pem ubuntu@${SERVER_IP} 'cd /var/www/html && git pull origin main'
                """
            }
        }
    }

    post {
        always {
            sh 'rm -f mykey.pem'
        }
        success {
            echo "✅ Deployment completed successfully"
        }
        failure {
            echo "❌ Deployment failed"
        }
    }
}
