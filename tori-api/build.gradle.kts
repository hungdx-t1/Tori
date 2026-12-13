// tori-api build.gradle.kts

dependencies {
    api(project(":tori-base"))
    api(libs.jda) {
        exclude(group = "org.slf4j", module = "slf4j-api")
        exclude(group = "com.google.code.findbugs", module = "jsr305")
        exclude(group = "com.fasterxml.jackson.core", module = "jackson-core")
        exclude(group = "com.fasterxml.jackson.core", module = "jackson-databind")
    }

    // implementation(libs.tink)
    implementation(libs.jsoup)
}