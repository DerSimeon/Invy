import proguard.gradle.ProGuardTask
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import xyz.jpenilla.runpaper.task.RunServer

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.shadow)
    alias(libs.plugins.userdev)
    alias(libs.plugins.runtask)
    alias(libs.plugins.resourcefactory)
    alias(libs.plugins.proguard)
}

group = "lol.simeon"
version = "1.0-SNAPSHOT"
description = "Invy - Inventory Spy for PaperMC"

repositories {
    mavenCentral()
    maven("https://repo.triumphteam.dev/snapshots")
}

dependencies {
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
    implementation(libs.stdlib)
    implementation(libs.triumph)

    testImplementation(kotlin("test"))
    testImplementation(libs.testify.junit)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

kotlin {
    jvmToolchain(21)

    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

val java21Compiler = javaToolchains.compilerFor {
    languageVersion.set(JavaLanguageVersion.of(21))
}

configure<SourceSetContainer> {
    named("main") {
        java.srcDir("src/main/kotlin")
    }
}

tasks.register<ProGuardTask>("obfuscateJar") {
    group = "build"
    description = "Obfuscates the plugin jar using ProGuard to make reverse engineering more difficult. The resulting jar is saved as build/libs/diagnostic-1.0-SNAPSHOT-obf.jar."
    dependsOn(tasks.shadowJar)

    injars(tasks.shadowJar.get().archiveFile)
    outjars(layout.buildDirectory.file("libs/${project.name}-${project.version}-obf.jar"))

    libraryjars(
        mapOf("jarfilter" to "!**.jar", "filter" to "!module-info.class"),
        java21Compiler.map { it.metadata.installationPath.file("jmods/java.base.jmod").asFile }
    )
    val proguardLibraryJars = configurations.compileClasspath.get().filter { file ->
        file.extension != "jmod" && "${File.separator}jmods${File.separator}" !in file.path
    }
    libraryjars(proguardLibraryJars)

    configuration("proguard.pro")
}

tasks.named("proguard") {
    enabled = false
}

tasks.withType<ProGuardTask>().configureEach {
    notCompatibleWithConfigurationCache("The ProGuard Gradle task captures project state.")
}

tasks.build {
    dependsOn("obfuscateJar")
}

tasks.test {
    useJUnitPlatform()
    dependsOn(tasks.named<ProGuardTask>("obfuscateJar"))
    systemProperty("testify.realTests", providers.gradleProperty("testify.realTests").orElse("false").get())
}

tasks.withType<RunServer> {
    dependsOn("obfuscateJar")
    val buildPath = project.layout.buildDirectory.file("libs/${project.name}-${project.version}-obf.jar").get().asFile.absolutePath
    pluginJars(buildPath)
}

runPaper {
    disablePluginJarDetection()
}

paperPluginYaml {
    name = "Invy"
    this.version = project.version.toString()
    this.description = project.description.toString()
    apiVersion = "1.21"
    main = "lol.simeon.invy.Invy"
    author = "DerSimeon"
}
