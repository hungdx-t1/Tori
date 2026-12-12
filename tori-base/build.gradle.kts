dependencies {
    // Logger dependencies
    implementation(libs.jansi)
    implementation(libs.terminalconsoleappender) {
        exclude(group = "org.apache.logging.log4j", module = "log4j-core")
        exclude(group = "org.jline", module = "jline-reader")
    }
    implementation(libs.jline.reader)
    implementation(libs.log4j.api)
    implementation(libs.log4j.core)
    implementation(libs.log4j.slf4j2.impl) {
        exclude(group = "org.slf4j", module = "slf4j-api")
    }
    implementation(libs.slf4j.api)

    // File reader dependencies
    implementation(libs.snakeyaml)
    implementation(libs.jackson.core)
    implementation(libs.jackson.databind)
    implementation(libs.tools.jackson.databind)
    // implementation(libs.dotenv.java)

    // Annotation dependencies
    compileOnly(libs.annotations)
    implementation(libs.jspecify)
}