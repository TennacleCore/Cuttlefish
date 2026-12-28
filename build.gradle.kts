import java.time.Duration

plugins {
    id("dev.kikugie.loom-back-compat")
}

// -Pdebug=true: the debug tools, which a normal build compiles out
val debug = providers.gradleProperty("debug").map { it == "true" }.getOrElse(false)
version = "${sc.properties["mod.version"]}${if (debug) "-debug" else ""}+${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

val java = if (sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
    maven("https://maven.isxander.dev/releases/") {
        content { includeGroup("dev.isxander") }
    }
    maven("https://maven.quiltmc.org/repository/release/") {
        content { includeGroup("org.quiltmc.parsers") }
    }
    maven("https://repo.polyfrost.org/releases/") {
        content { includeGroup("org.polyfrost.oneconfig") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    val keys = if (sc.current.parsed >= "26.1") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"
    for (module in listOf("fabric-networking-api-v1", "fabric-command-api-v2", "fabric-resource-loader-v1", "fabric-client-gametest-api-v1", "fabric-lifecycle-events-v1", "fabric-screen-api-v1", keys))
        modImplementation(fabricApi.module(module, sc.properties["deps.fabric_api"]))

    modCompileOnly("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}") { isTransitive = false }
    // players have all of Fabric API
    modLocalRuntime("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    for (module in listOf("config", "config-impl"))
        compileOnly("org.polyfrost.oneconfig:$module:${sc.properties["deps.oneconfig"]}") { isTransitive = false }
    // OneConfig's buttons take a Kotlin function; it brings Kotlin itself
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")

    testImplementation("net.fabricmc:fabric-loader-junit:${sc.properties["deps.fabric_loader"]}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

loom {
    runConfigs.named("client") {
        preferGradleTask = true
        runDirectory = rootProject.file("run")
    }
}

// opens a real client: runClientGameTest
fabricApi.configureTests {
    createSourceSet = true
    modId = "cuttlefish-gametest"
    enableGameTests = false
    enableClientGameTests = true
}

// the recorded courses, for the running client too
dependencies { "gametestImplementation"(sourceSets.test.get().output) }

loom.runConfigs.configureEach { vmArg("-Dcuttlefish.courses=${rootProject.file("recorder/courses")}") }

// three parts, each in a client of its own, so they can run at once
val gameTests = listOf("Rules", "Checks", "Courses").map { part ->
    loom.runConfigs.create("client$part") {
        inherit(loom.runConfigs["clientGameTest"])
        runDirectory = layout.buildDirectory.dir("run/client$part")
        vmArg("-Dcuttlefish.gametest=$part")
        // -Pchecks=Block,Screen runs those parts of Checks only
        providers.gradleProperty("checks").orNull?.let { vmArg("-Dcuttlefish.checks=$it") }
        // clients starting at once would unpack these over each other
        vmArg("-Dorg.lwjgl.system.SharedLibraryExtractPath=${layout.buildDirectory.dir("run/client$part/natives").get()}")
    }
    "runClient$part"
}
// a hung client fails
tasks.matching { it.name in gameTests }.configureEach { timeout = Duration.ofMinutes(6) }
tasks.register("gameTests") {
    group = "verification"
    dependsOn(gameTests)
}

val buildFlags = layout.buildDirectory.dir("generated/buildFlags")
val writeBuildFlags = tasks.register("writeBuildFlags") {
    val out = buildFlags
    val on = debug
    inputs.property("debug", on)
    outputs.dir(out)
    doLast {
        val file = out.get().file("io/github/term4/cuttlefish/Build.java").asFile
        file.parentFile.mkdirs()
        file.writeText("package io.github.term4.cuttlefish;\n\npublic final class Build {\n    public static final boolean DEBUG = $on;\n\n    private Build() {}\n}\n")
    }
}
sourceSets.main { java.srcDir(writeBuildFlags) }

extensions.configure<JavaPluginExtension> {
    withSourcesJar()
    sourceCompatibility = java
    targetCompatibility = java
    toolchain.languageVersion = JavaLanguageVersion.of(java.majorVersion)
}

tasks {
    processResources {
        val props = mapOf(
            "version" to sc.properties["mod.version"],
            "minecraft" to sc.properties["mod.mc_compat"],
            "java" to java.majorVersion,
        )
        inputs.properties(props)
        filesMatching(listOf("fabric.mod.json", "*.mixins.json")) { expand(props) }
    }

    test {
        useJUnitPlatform()
        val courses = rootProject.file("recorder/courses")
        inputs.dir(courses)
        systemProperty("cuttlefish.courses", courses.path)
    }

    withType<Jar> { from(rootProject.file("LICENSE")) }

    register<Copy>("collect") {
        group = "build"
        description = "Every version's jar into build/libs of the root"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs"))
    }
}
