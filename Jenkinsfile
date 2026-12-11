pipeline {
    agent any

    environment {
        PORT = '3000'
        BASE_URL = 'http://localhost:3000'
    }

    stages {
        stage('Install & Typecheck') {
            steps {
                sh 'npm ci'
                sh 'npm run typecheck'
            }
        }

        stage('Start Application') {
            steps {
                sh '''
                    nohup npm start > app.log 2>&1 &
                    echo $! > app.pid
                    for i in $(seq 1 20); do
                        if curl -sf http://localhost:3000/api/health > /dev/null; then
                            exit 0
                        fi
                        sleep 1
                    done
                    exit 1
                '''
            }
        }

        stage('Selenium POM Tests & Extent Report') {
            steps {
                dir('selenium') {
                    sh 'mvn test -DbaseUrl=${BASE_URL} -Dheadless=true'
                }
            }
        }

        stage('Cypress E2E Test') {
            steps {
                sh 'npx cypress run'
            }
        }

        stage('JMeter Load Tests (3 Scenarios)') {
            steps {
                sh '''
                    mkdir -p jmeter/results
                    jmeter -n -t jmeter/01_create_shipment_load.jmx -l jmeter/results/01_create.jtl
                    jmeter -n -t jmeter/02_track_timeline_load.jmx -l jmeter/results/02_track.jtl
                    jmeter -n -t jmeter/03_update_events_stress.jmx -l jmeter/results/03_events.jtl
                '''
            }
        }
    }

    post {
        always {
            sh '''
                if [ -f app.pid ]; then
                    kill $(cat app.pid) || true
                    rm -f app.pid app.log
                fi
            '''
            archiveArtifacts artifacts: 'selenium/reports/**, selenium/screenshots/**, selenium/logs/**, jmeter/results/**, docs/**', allowEmptyArchive: true
        }
    }
}
