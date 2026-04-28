plugins {
    id("java")
    `java-library`
}

group = "com.lahuca"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.+")
    testImplementation("org.mockito:mockito-inline:5.+")
    testImplementation("io.netty:netty-all:4.2.12.Final")

    compileOnly("com.google.code.gson:gson:2.10.1")
    implementation("net.kyori:adventure-api:4.24.0")
    implementation("net.kyori:adventure-text-serializer-gson:4.24.0")
    implementation("com.github.ben-manes.caffeine:caffeine:3.2.0")
    compileOnly("io.netty:netty-all:4.2.12.Final")
}

tasks.test {
    useJUnitPlatform()
}