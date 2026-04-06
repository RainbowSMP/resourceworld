import net.minecrell.pluginyml.paper.PaperPluginDescription
import xyz.jpenilla.runpaper.task.RunServer
import xyz.jpenilla.runtask.task.AbstractRun

plugins {
    java
    id("xyz.jpenilla.run-paper") version "2.3.1"
    id("de.eldoria.plugin-yml.paper") version "0.8.0"
    id("com.gradleup.shadow") version "9.0.0-beta10"
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

group = "com.rainbowsmp.resourceworld"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.xyrisdev.com/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
    maven("https://repo.extendedclip.com/releases/")
}

dependencies {
    implementation(libs.xlibrary)

    annotationProcessor(libs.lombok)

    compileOnly(libs.lombok)
    compileOnly(libs.paper.api)
    compileOnly("me.clip:placeholderapi:2.11.7")

    paperLibrary("org.incendo:cloud-paper:2.0.0-beta.14")
    paperLibrary("org.incendo:cloud-annotations:2.0.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

tasks.shadowJar {
    archiveClassifier.set("")

    relocate(
        "com.xyrisdev.library",
        "com.rainbowsmp.resourceworld.libs.library"
    )
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

runPaper.folia.registerTask()

val plugins = runPaper.downloadPluginsSpec {
    modrinth("viaversion", "5.6.0")
    modrinth("viabackwards", "5.6.0")
    modrinth("placeholderapi", "2.11.7")
    url("https://ci.lucko.me/job/LuckPerms-Folia/lastBuild/artifact/bukkit/loader/build/libs/LuckPerms-Bukkit-5.5.11.jar")
}

tasks.withType<RunServer>().configureEach {
    minecraftVersion("1.21.11")
    downloadPlugins.from(plugins)
}

tasks.named<RunServer>("runServer") {
    runDirectory.set(rootProject.layout.projectDirectory.dir("servers/paper"))
}

tasks.named<RunServer>("runFolia") {
    runDirectory.set(rootProject.layout.projectDirectory.dir("servers/folia"))
}

@Suppress("UnstableApiUsage")
tasks.withType<AbstractRun>().configureEach {
    javaLauncher = javaToolchains.launcherFor {
        vendor = JvmVendorSpec.JETBRAINS
        languageVersion = JavaLanguageVersion.of(21)
    }

    jvmArgs(
            "-XX:+AllowEnhancedClassRedefinition",
            "-Dcom.mojang.eula.agree=true",
            "-Dnet.kyori.ansi.colorLevel=truecolor"
    )
}

paper {
    name = "resourceworld"
    version = project.version.toString()
    apiVersion = "1.21"

    main = "com.rainbowsmp.resourceworld.ResourceWorldPlugin"
    bootstrapper = "com.rainbowsmp.resourceworld.loader.PaperBootstrapper"
    loader = "com.rainbowsmp.resourceworld.loader.PaperLibraryLoader"

    generateLibrariesJson = true

    authors = listOf("darkxx16")

    serverDependencies {
        register("PlaceholderAPI") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = true
        }
        register("Multiverse-Core") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = false
        }
        register("Worlds") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = false
        }
    }
}

tasks.generatePaperPluginDescription {
    useDefaultCentralProxy()
}