require(JavaVersion.current().majorVersion == "26") {
    "Gradle 실행에 JDK 26이 필요합니다. JAVA_HOME을 확인하세요."
}

rootProject.name = "inf-spring-ai-3m"

include(
    "missing-idempotency",
    "tx-external-call",
    "n-plus-one",
    "anemic-domain-model",
    "verification-gate-preview"
)

dependencyResolutionManagement {
    repositories { mavenCentral() }
}
