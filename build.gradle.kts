import java.time.Duration

plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

val java = if (sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

repositories {
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroup("com.terraformersmc") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    for (module in listOf("fabric-networking-api-v1", "fabric-command-api-v2", "fabric-resource-loader-v1", "fabric-client-gametest-api-v1"))
        modImplementation(fabricApi.module(module, sc.properties["deps.fabric_api"]))

    modCompileOnly("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}") { isTransitive = false }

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
        // clients starting at once would unpack these over each other
        vmArg("-Dorg.lwjgl.system.SharedLibraryExtractPath=${layout.buildDirectory.dir("run/client$part/natives").get()}")
    }
    "runClient$part"
}
// a hung client fails
tasks.matching { it.name in gameTests }.configureEach { timeout = Duration.ofMinutes(4) }
tasks.register("gameTests") {
    group = "verification"
    dependsOn(gameTests)
}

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
