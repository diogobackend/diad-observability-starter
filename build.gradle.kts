plugins {
    `java-library`
    `maven-publish`
    jacoco
    checkstyle
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.diadsimulation"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }

    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:4.0.8")
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2025.1.2")
    }
}

dependencies {
    // Spring Boot
    api("org.springframework.boot:spring-boot-starter-actuator")
    api("org.springframework.boot:spring-boot-autoconfigure")

    // Logging
    api("org.slf4j:slf4j-api")
    implementation("ch.qos.logback:logback-classic")

    // OpenTelemetry and tracing
    api("org.springframework.boot:spring-boot-starter-opentelemetry")

    // Metrics
    api("io.micrometer:micrometer-core")
    implementation("io.micrometer:micrometer-registry-prometheus")

    // HTTP instrumentation
    compileOnly("org.springframework:spring-web")
    compileOnly("jakarta.servlet:jakarta.servlet-api")

    // Configuration processor
    annotationProcessor(
        "org.springframework.boot:spring-boot-configuration-processor"
    )

    // Tests
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework:spring-web")
    testImplementation("jakarta.servlet:jakarta.servlet-api")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    compileOnly("org.springframework.boot:spring-boot-restclient")
    testImplementation("org.springframework.boot:spring-boot-restclient")

    compileOnly("io.github.openfeign:feign-core")
    testImplementation("io.github.openfeign:feign-core")

    compileOnly("org.springframework:spring-webflux")
    compileOnly("io.projectreactor:reactor-core")

    testImplementation("org.springframework:spring-webflux")
    testImplementation("io.projectreactor:reactor-test")

    compileOnly("org.springframework.boot:spring-boot-webclient")
    testImplementation("org.springframework.boot:spring-boot-webclient")

    compileOnly("org.springframework.boot:spring-boot-reactor")
    testImplementation("org.springframework.boot:spring-boot-reactor")

    implementation("io.micrometer:context-propagation")
    implementation("org.springframework.boot:spring-boot-starter-aspectj")
}

jacoco {
    toolVersion = "0.8.14"
}

checkstyle {
    toolVersion = "14.5.0"
    configFile = file("config/checkstyle/checkstyle.xml")
    isIgnoreFailures = false
    maxWarnings = 0
}

tasks.withType<Test> {
    useJUnitPlatform()

    testLogging {
        events("passed", "skipped", "failed")
    }

    afterSuite(
        KotlinClosure2<TestDescriptor, TestResult, Unit>({ descriptor, result ->
            if (descriptor.parent == null) {
                println(
                    "Resultado: ${result.testCount} testes | " +
                            "${result.successfulTestCount} passaram | " +
                            "${result.failedTestCount} falharam | " +
                            "${result.skippedTestCount} ignorados",
                )
            }
        }),
    )
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)

    violationRules {
        rule {
            limit {
                minimum = "1.00".toBigDecimal()
            }
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            versionMapping {
                usage("java-api") {
                    fromResolutionOf("runtimeClasspath")
                }
                usage("java-runtime") {
                    fromResolutionResult()
                }
            }
        }
    }

    repositories {
        maven {
            name = "GitHubPackages"

            url = uri(
                "https://maven.pkg.github.com/diogobackend/diad-observability-starter"
            )

            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}