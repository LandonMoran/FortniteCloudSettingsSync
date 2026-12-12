plugins {
    kotlin("jvm")
    application
}

dependencies {
    implementation(project(":fortnite-api"))
    implementation("com.google.code.gson:gson:2.11.0")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

application {
    mainClass.set("com.fortnitecloud.endpoint.cli.MainKt")
}
