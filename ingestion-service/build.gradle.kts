plugins {
    id("org.springframework.boot") version "3.3.4"
    id("io.spring.dependency-management")
    id("java")
}

dependencies {
    implementation(project(":common"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("io.micrometer:micrometer-tracing-bridge-brave")
    implementation("io.zipkin.reporter2:zipkin-reporter-brave")

    // Avro + Apicurio SerDes
    implementation("org.apache.avro:avro:1.11.3")
    implementation("io.apicurio:apicurio-registry-serdes-avro-serde:2.6.5.Final")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
