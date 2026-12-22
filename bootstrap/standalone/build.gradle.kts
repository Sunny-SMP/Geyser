import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer

plugins {
    application
    id("geyser.platform-conventions")
}

dependencies {
    api(projects.core)

    implementation(libs.pearl.console.log4j) {
        exclude("org.apache.logging.log4j")
    }

    implementation(libs.bundles.jline)
    implementation(libs.bundles.log4j)

    implementation(libs.gson.runtime)
}

indra {
    javaVersions {
        target(25)
    }
}

application {
    mainClass.set("org.geysermc.geyser.platform.standalone.GeyserStandaloneBootstrap")
}

tasks.named<Jar>("jar") {
    manifest {
        // log4j provides multi-release java 9 code which resolves https://github.com/GeyserMC/Geyser/issues/3693
        attributes("Multi-Release" to true)
        // jline's FFM terminal provider and pearl make native calls
        attributes("Enable-Native-Access" to "ALL-UNNAMED")
    }
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    archiveBaseName.set("Geyser-Standalone")

    transform(Log4j2PluginsCacheFileTransformer())
    // https://gradleup.com/shadow/configuration/merging/#handling-duplicates-strategy
    filesMatching("META-INF/org/apache/logging/log4j/core/config/plugins/Log4j2Plugins.dat") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

tasks.named<JavaExec>("run") {
    val dir = projectDir.resolve("run")
    dir.mkdirs()
    jvmArgs("-Dio.netty.leakDetection.level=PARANOID", "--enable-native-access=ALL-UNNAMED")
    workingDir = dir

    standardInput = System.`in`
}
