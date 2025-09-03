plugins {
	java
	id("org.springframework.boot") version "3.3.4"
	id("io.spring.dependency-management") version "1.1.6"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(23)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-pulsar-reactive")
	implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
	implementation("org.springframework.boot:spring-boot-starter-integration")
	implementation("org.springframework.integration:spring-integration-ftp")
	implementation("org.springframework.integration:spring-integration-event")
	implementation("org.springframework.integration:spring-integration-kafka")
	implementation("org.springframework.security:spring-security-crypto")
	implementation("org.springframework.kafka:spring-kafka")
	implementation("org.apache.ftpserver:ftpserver-core:1.2.0")
	implementation("org.apache.ftpserver:ftplet-api:1.2.0")
	implementation("org.apache.sshd:sshd-sftp:2.14.0")
	implementation("io.projectreactor:reactor-core")
	implementation("io.projectreactor.kafka:reactor-kafka")
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("io.projectreactor:reactor-test")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.integration:spring-integration-test")
	testImplementation("org.springframework.kafka:spring-kafka-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
