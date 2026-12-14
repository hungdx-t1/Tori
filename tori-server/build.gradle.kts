// tori-server build.gradle.kts
import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer
import org.gradle.api.tasks.JavaExec
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.kotlin.dsl.java
import java.io.File
import java.net.URL
import java.net.URLClassLoader
import java.util.Collections
import java.util.Enumeration
import java.util.zip.ZipFile
import java.io.OutputStream
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven

tasks.withType<AbstractPublishToMaven>().configureEach {
    enabled = false
}

plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(project(":tori-base"))
    api(project(":tori-api"))

    api(libs.jline.reader)
    api(libs.jline.terminal)
    runtimeOnly(libs.jline.terminal.jni)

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
val mergedDatDir = layout.buildDirectory.dir("generated/log4j")

val mergeLog4jPluginsDat = tasks.register("mergeLog4jPluginsDat") {
    dependsOn(tasks.named("classes"))   // have .dat of GuiLogAppender by annotation processor produce
    val runtimeCp = configurations.runtimeClasspath
    val ownClasses = sourceSets.main.get().output.classesDirs
    val outFile = mergedDatDir.map { it.file("core-plugins.dat") }
    inputs.files(runtimeCp, ownClasses)
    outputs.file(outFile)

    doLast {
        val jars = runtimeCp.get().files.filter { it.extension == "jar" }
        val urls = mutableListOf<URL>()
        jars.forEach { jar ->
            ZipFile(jar).use { z ->
                if (z.getEntry("$datPath/Log4j2Plugins.dat") != null)
                    urls += URL("jar:${jar.toURI()}!/$datPath/Log4j2Plugins.dat")
            }
        }
        ownClasses.files.map { File(it, "$datPath/Log4j2Plugins.dat") }
            .filter { it.exists() }.forEach { urls += it.toURI().toURL() }

        val tool = jars.filter { it.name.startsWith("log4j-core-") || it.name.startsWith("log4j-api-") }
        val loader = URLClassLoader(tool.map { it.toURI().toURL() }.toTypedArray(), null)
        val cls = loader.loadClass("org.apache.logging.log4j.core.config.plugins.processor.PluginCache")
        val cache = cls.getConstructor().newInstance()
        cls.getMethod("loadCacheFiles", Enumeration::class.java)
            .invoke(cache, Collections.enumeration(urls))
        val f = outFile.get().asFile
        f.parentFile.mkdirs()
        f.outputStream().use { cls.getMethod("writeCache", OutputStream::class.java).invoke(cache, it) }
        loader.close()
    }
}

fun ShadowJar.useMergedLog4jDat() {
    dependsOn(mergeLog4jPluginsDat)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("$datPath/Log4j2Plugins.dat")
    from(mergedDatDir) {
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

tasks.shadowJar { useMergedLog4jDat() }
shadowJarDave.configure { useMergedLog4jDat() }