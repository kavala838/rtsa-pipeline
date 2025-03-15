plugins {
    id("org.springframework.boot") version "3.3.4"
    id("io.spring.dependency-management")
    id("java")
}
dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
}
