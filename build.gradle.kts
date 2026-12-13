// root build.gradle.kts
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    java
}

allprojects {
    group = "com.dianxin.tori"
    version = rootProject.libs.versions.tori.get()

    repositories {
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://maven.lavalink.dev/releases")
    }
}

subprojects {
    apply(plugin = "java-library")

    apply(plugin = "maven-publish")

    configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
            }
        }
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
        withSourcesJar()
        withJavadocJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Javadoc>().configureEach {
        options.encoding = "UTF-8"
        (options as StandardJavadocDocletOptions).apply {
            addStringOption("Xdoclint:none", "-quiet")
        }
    }

    dependencies {
        testImplementation(rootProject.libs.junit.jupiter.api)
        testRuntimeOnly(rootProject.libs.junit.platform.launcher)
        testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${rootProject.libs.versions.junit.get()}")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

tasks.register<Javadoc>("aggregateJavadoc") {
    group = "documentation"
    description = "Aggregates Javadoc across modules excluding tori-server"

    val docProjects = subprojects.filter { it.name != "tori-server" }
    dependsOn(docProjects.map { it.tasks.named("compileJava") })

    source(docProjects.map { it.the<SourceSetContainer>()["main"].allJava })
    classpath = files(docProjects.map { it.the<SourceSetContainer>()["main"].compileClasspath })
    setDestinationDir(layout.buildDirectory.dir("docs/javadocAggregate").get().asFile)

    options.encoding = "UTF-8"
    (options as StandardJavadocDocletOptions).apply {
        val rev = project.version.toString()
        windowTitle = "Tori API v$rev Documentation"
        docTitle = "Tori Framework v$rev API Documentation"
        addStringOption("Xdoclint:none", "-quiet")

        val overviewFile = file("javadoc/overview.html")
        if (overviewFile.exists()) {
            overview = overviewFile.absolutePath
        }

        links(
            "https://docs.jda.wiki/",
            "https://docs.oracle.com/en/java/javase/21/docs/api/"
        )
    }
}