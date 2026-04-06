plugins {
    java
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
    id("com.vaadin") version "24.5.4"
}

group = "co.gov.barrancabermeja"
version = "1.0.0"

extra["springAiVersion"] = "1.0.0-M3"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://repo.spring.io/milestone") }
}

vaadin {
    optimizeBundle = false
}

dependencies {
    // Spring AI
    implementation("org.springframework.ai:spring-ai-ollama-spring-boot-starter")
    implementation("org.springframework.ai:spring-ai-core")
    implementation("org.springframework.ai:spring-ai-spring-boot-autoconfigure")

    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation(platform("com.vaadin:vaadin-bom:24.5.4"))
    implementation("com.vaadin:vaadin-spring-boot-starter")
    runtimeOnly("com.h2database:h2")
    implementation("org.apache.pdfbox:pdfbox:3.0.2")
    implementation("org.apache.poi:poi-ooxml:5.3.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
    }
}

tasks.register("printClasspath") {
    doLast {
        println(sourceSets.main.get().runtimeClasspath.asPath)
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
