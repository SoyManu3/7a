node {
    try {
        stage('Build') {
            checkout scm
            sh 'mvn -B -ntp -DskipTests clean package'
        }

        stage('Test') {
            try {
                sh 'mvn -B -ntp verify'
            } finally {
                junit testResults: 'target/surefire-reports/TEST-*.xml',
                        allowEmptyResults: true
            }
        }

        stage('Deliver') {
            sh 'mvn -B -ntp compile exec:java -Dexec.mainClass=com.example.psp.Main -Dexec.args="src/test/resources/com/example/psp/prueba-1-tamano.txt"'
            sh 'mvn -B -ntp compile exec:java -Dexec.mainClass=com.example.psp.Main -Dexec.args="src/test/resources/com/example/psp/prueba-2-horas.txt"'
        }
    } finally {
        archiveArtifacts artifacts: 'target/site/jacoco/**, target/*.jar',
                allowEmptyArchive: true,
                fingerprint: true
    }
}
