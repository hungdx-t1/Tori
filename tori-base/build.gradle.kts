// tori-base build.gradle.kts
dependencies {
    // Logger dependencies
    implementation(libs.jansi)
    api(libs.terminalconsoleappender) {
        exclude(group = "org.apache.logging.log4j", module = "log4j-core")
        exclude(group = "org.jline", module = "jline-reader")
    }
    implementation(libs.jline.reader)
    api(libs.log4j.api)
    api(libs.log4j.core)
    api(libs.log4j.slf4j2.impl) {
        exclude(group = "org.slf4j", module = "slf4j-api")
    }
    api(libs.slf4j.api)

    // File reader dependencies
    api(libs.snakeyaml)
    api(libs.jackson.core)
    api(libs.jackson.databind)
    api(libs.tools.jackson.databind)
    // implementation(libs.dotenv.java)

    // Annotation dependencies
    api(libs.annotations)
    api(libs.jspecify)
}