plugins {
    id("quark.published")
}

description = "Quark dependency loader for Fabric mods"

dependencies {
    api(project(":quark-dependency"))
    api(project(":quark-logger"))
    compileOnly("net.fabricmc:fabric-loader:0.20.1")
    compileOnly("org.slf4j:slf4j-api:2.0.20")
}
