plugins {
    `java-library`
    `maven-publish`
}

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    api("dev.lumenmp.common:common:0.0.1")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    annotationProcessor("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("redis.clients:jedis:8.1.0")
    implementation("com.google.code.gson:gson:2.15.0")
}

publishing {
    publications {
        create<MavenPublication>("client") {
            from(components["java"])
            groupId = project.group.toString() + "." + project.name
        }
    }
}
