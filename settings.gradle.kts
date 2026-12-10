pluginManagement {
    includeBuild("build-logic")
}

rootProject.name = "quark"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://hub.spigotmc.org/nexus/content/groups/public/")
        maven("https://maven.fabricmc.net/") {
            content { includeGroup("net.fabricmc") }
        }
    }
}

module("quark-common", "common")
module("quark-platform-api", "platform/api")
module("quark-dependency", "lib/dependency")
module("quark-logger", "lib/logger")
module("quark-update", "lib/update")
module("quark-config", "lib/config/core")
module("quark-config-yaml", "lib/config/format-yaml")
module("quark-config-validator", "lib/config/validator")
module("quark-config-serdes-bukkit", "lib/config/serdes-bukkit")
module("quark-bom", "bom")
module("quark-gradle-plugin", "gradle/plugin")

setOf(
    "bukkit",
    "bungee",
    "fabric",
    "paper",
    "velocity"
).forEach {
    module("quark-$it", "platform/$it")
}

fun module(name: String, path: String) {
    include(":$name")
    project(":$name").projectDir = file(path)
}
