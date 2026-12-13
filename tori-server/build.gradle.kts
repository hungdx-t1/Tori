// tori-server build.gradle.kts
import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer
import org.gradle.api.tasks.JavaExec
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(project(":tori-base"))
    api(project(":tori-api"))

    annotationProcessor(libs.log4j.core)

    implementation(libs.reflections) {
        exclude(group = "org.slf4j", module = "slf4j-api")
    }
    implementation(libs.flatlaf)
}

val commonExcludes = listOf(
    "META-INF/*.SF",
    "META-INF/*.DSA",
    "META-INF/*.RSA",
    "META-INF/LICENSE*",
    "META-INF/NOTICE*",
    "META-INF/DEPENDENCIES",
    "module-info.class",
    "META-INF/versions/**/module-info.class",
    "natives/linux-x86/**",
    "natives/linux-arm/**",
    "natives/linux-armhf/**",
    "natives/linux-aarch32/**",
    "natives/win-x86/**",
    "natives/win32-x86/**",
    "**/*-x86.dll",
    "**/*-x86.so",
    "**/*_x86.so"
)

tasks.shadowJar {
    archiveBaseName.set("tori-server-core")
    archiveClassifier.set("")

    mergeServiceFiles()
    // transform(Log4j2PluginsCacheFileTransformer::class.java)

    manifest {
        attributes["Main-Class"] = "com.dianxin.tori.server.Main"
    }

    exclude(commonExcludes)
}

val daveRuntimeClasspath by configurations.creating {
    extendsFrom(configurations.runtimeClasspath.get())
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
    }
}

dependencies {
    add(daveRuntimeClasspath.name, project(":tori-extension-dave"))
}

val datPath = "META-INF/org/apache/logging/log4j/core/config/plugins"

val extractLog4jCoreDat = tasks.register<Copy>("extractLog4jCoreDat") {
    val coreJar = configurations.runtimeClasspath.map { cp ->
        cp.files.first { it.name.startsWith("log4j-core-") }
    }
    from(zipTree(coreJar)) {
        include("$datPath/Log4j2Plugins.dat")
        eachFile { path = "core-plugins.dat" }   // rename to prevent exclude
        includeEmptyDirs = false
    }
    into(layout.buildDirectory.dir("generated/log4j"))
}

fun ShadowJar.useCoreLog4jDat() {
    dependsOn(extractLog4jCoreDat)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("$datPath/Log4j2Plugins.dat")          // loại .dat của mọi thư viện khác
    from(layout.buildDirectory.dir("generated/log4j")) {
        rename("core-plugins.dat", "Log4j2Plugins.dat")
        into(datPath)
    }
}

val shadowJarDave = tasks.register<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJarDave") {
    group = "shadow"
    description = "Builds shaded JAR with tori-extension-dave (Java 25)"

    archiveBaseName.set("tori-server-full-dave")
    archiveClassifier.set("")

    from(sourceSets.main.get().output)
    configurations = listOf(daveRuntimeClasspath)

    mergeServiceFiles()
    // transform(Log4j2PluginsCacheFileTransformer::class.java)

    manifest {
        attributes["Main-Class"] = "com.dianxin.tori.server.Main"
    }

    exclude(commonExcludes)
}

val runDir = layout.buildDirectory.dir("run-test")

val runCoreJar = tasks.register<JavaExec>("runCoreJar") {
    group = "application"
    description = "Builds and runs tori-server-core fat JAR"

    dependsOn(tasks.shadowJar)
    workingDir = runDir.get().asFile.apply { mkdirs() }
    classpath = files(tasks.shadowJar.flatMap { it.archiveFile })
    standardInput = System.`in`
}

val runDaveJar = tasks.register<JavaExec>("runDaveJar") {
    group = "application"
    description = "Builds and runs tori-server-full-dave fat JAR"

    dependsOn(shadowJarDave)
    workingDir = runDir.get().asFile.apply { mkdirs() }
    classpath = files(shadowJarDave.flatMap { it.archiveFile })
    standardInput = System.`in`

    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    })
}

tasks.shadowJar { useCoreLog4jDat() }
shadowJarDave.configure { useCoreLog4jDat() }