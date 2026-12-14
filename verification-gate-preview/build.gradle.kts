import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    java
}

dependencies {
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.14.4")
}

val fromRoot = gradle.startParameter.currentDir == rootDir
val named = gradle.startParameter.taskNames.any { it.contains("verification-gate-preview:") }
val runVerification = !fromRoot || named

tasks.named<Test>("test") {
    testLogging.exceptionFormat = TestExceptionFormat.FULL
    onlyIf {
        if (!runVerification) {
            println("verification-gate-preview: 의도적으로 실패하는 구조 검사는 직접 지정할 때만 실행합니다.")
        }
        runVerification
    }
}
