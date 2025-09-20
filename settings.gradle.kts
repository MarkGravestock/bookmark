rootProject.name = "bookmark"

include("application")
include("performanceTest")

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("./libs.versions.toml"))
        }
    }
}
