import xyz.jpenilla.gremlin.gradle.WriteDependencySet

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.shadow)
    alias(libs.plugins.userdev)
    alias(libs.plugins.runtask)
    alias(libs.plugins.resourcefactory)
    alias(libs.plugins.gremlin)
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
    runtimeDownload(libs.stdlib)
    runtimeDownload(libs.triumph)
}

gremlin {
    defaultJarRelocatorDependencies.set(true)
    defaultGremlinRuntimeDependency.set(true)
}

configurations.compileOnly {
    extendsFrom(configurations.runtimeDownload.get())
}

tasks.withType<WriteDependencySet> {
    outputFileName.set("invy-dependencies.txt")
    repos.add("https://repo.papermc.io/repository/maven-public/")
    repos.add("https://repo.maven.apache.org/maven2/")
    repos.add("https://repo.triumphteam.dev/snapshots/")
}

configure<SourceSetContainer> {
    named("main") {
        java.srcDir("src/main/kotlin")
    }
}

paperPluginYaml {
    name = "Invy"
    this.version = project.version.toString()
    this.description = project.description.toString()
    apiVersion = "1.21"
    main = "lol.simeon.invy.Invy"
    author = "DerSimeon"
    loader = "lol.simeon.invy.boot.InvyPluginLoader"
    bootstrapper = "lol.simeon.invy.boot.InvyBootstrapper"
}