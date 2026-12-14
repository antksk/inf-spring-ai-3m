plugins {
    id("org.springframework.boot") version "4.1.3" apply false
}

subprojects {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(26))
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        outputs.upToDateWhen { false }
        testLogging.showStandardStreams = true
        systemProperty(
            "junit.jupiter.testclass.order.default",
            "org.junit.jupiter.api.ClassOrderer\$ClassName"
        )
    }
}
