// tori-lavaplayer build.gradle.kts
dependencies {
    api(project(":tori-api"))
    api(libs.lavaplayer) {
        exclude(group = "org.jsoup", module = "jsoup")
        exclude(group = "com.fasterxml.jackson.core", module = "jackson-core")
        exclude(group = "com.fasterxml.jackson.core", module = "jackson-databind")
        exclude(group = "org.mozilla", module = "rhino-engine")
        exclude(group = "commons-io", module = "commons-io")
        exclude(group = "commons-codec", module = "commons-codec")
    }

    implementation(libs.commons.codec)
    implementation(libs.commons.io)
    runtimeOnly(libs.rhino.engine)

    api(libs.lavalink.youtube.v2)
    api(libs.lavalink.youtube.common)
}