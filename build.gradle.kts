plugins {
    id("java")
    id("com.gradleup.shadow") version "9.4.0"
    id("org.allaymc.gradle.plugin") version "0.2.1"
}

group = "org.kanelucky.treecap"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allay {
    api = "0.28.0"

    plugin {
        entrance = "org.kanelucky.treecap.TreeCap"
        authors += "Kanelucky"
        website = "https://github.com/Kanelucky/TreeCap"
    }
}

dependencies {
    compileOnly(group = "org.projectlombok", name = "lombok", version = "1.18.34")
    implementation("eu.okaeri:okaeri-configs-yaml-snakeyaml:6.1.0-beta.1")
    implementation("eu.okaeri:okaeri-configs-serdes-commons:6.1.0-beta.1")
    annotationProcessor(group = "org.projectlombok", name = "lombok", version = "1.18.34")
}