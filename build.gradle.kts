plugins {
    kotlin("jvm") version "2.1.21"
}

group = "br.com.vexpera.kooglabs"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {

    implementation("ai.koog:prompt-executor-openrouter-client-jvm:0.3.0")
    implementation("ai.koog:koog-agents:0.5.1")

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}