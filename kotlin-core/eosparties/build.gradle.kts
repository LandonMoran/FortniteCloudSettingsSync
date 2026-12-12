plugins {
    kotlin("jvm")
}

// A plain JVM module: the Android app and any future desktop build can use it,
// and the tests run without an emulator. No dependencies beyond the Kotlin
// standard library, so it adds nothing to the APK size.
dependencies {
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = false
    }
}
