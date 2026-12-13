// tori-extension-dave build.gradle.kts
dependencies {
    implementation(project(":tori-base"))
    implementation(project(":tori-lavaplayer"))

    api(libs.jdave.api) {
        exclude(group = "org.slf4j", module = "slf4j-api")
    }
    runtimeOnly(libs.jdave.native.linux.x8664)
    runtimeOnly(libs.jdave.native.linux.aarch64)
    runtimeOnly(libs.jdave.native.win.x8664)
    runtimeOnly(libs.jdave.native.darwin)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).apply {
        links("https://docs.oracle.com/en/java/javase/25/docs/api/")
    }
}