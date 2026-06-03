import proguard.gradle.ProGuardTask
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

    libraryjars("${System.getProperty("java.home")}/jmods/java.base.jmod")
    libraryjars(configurations.compileClasspath.get().files)

    configuration("proguard.pro")
}

tasks.build {
    dependsOn("obfuscateJar")
}

tasks.withType<RunServer> {
    dependsOn(tasks.named<ProGuardTask>("obfuscateJar"))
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