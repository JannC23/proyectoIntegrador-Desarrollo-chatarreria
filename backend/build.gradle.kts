plugins {
    java
    application
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

// Permite arrancar el backend con: ./gradlew run
application {
    mainClass = "ChatarreriaApp"
}

tasks.test {
    useJUnitPlatform()
    testLogging.showStandardStreams = true
}
