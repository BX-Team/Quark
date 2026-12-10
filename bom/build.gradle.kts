plugins {
    id("quark.bom")
}

description = "Bill of materials that aligns the versions of all Quark modules"

dependencies {
    constraints {
        api(project(":quark-common"))
        api(project(":quark-platform-api"))
        api(project(":quark-dependency"))
        api(project(":quark-logger"))
        api(project(":quark-update"))
        api(project(":quark-config"))
        api(project(":quark-config-yaml"))
        api(project(":quark-config-validator"))
        api(project(":quark-config-serdes-bukkit"))
        api(project(":quark-bukkit"))
        api(project(":quark-bungee"))
        api(project(":quark-fabric"))
        api(project(":quark-paper"))
        api(project(":quark-velocity"))
    }
}
