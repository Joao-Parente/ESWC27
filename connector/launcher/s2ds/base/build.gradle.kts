plugins {
    `java-library`
    id("application")
    alias(libs.plugins.shadow)
}


dependencies {

    implementation(project(":launcher:base:connector"))


    implementation(project(":launcher:s2ds:api-extension"))
    implementation(project(":launcher:s2ds:asset2item"))

}

application {
    mainClass.set("$group.boot.system.runtime.BaseRuntime")
}

var distTar = tasks.getByName("distTar")
var distZip = tasks.getByName("distZip")


tasks.named("startScripts") {
    dependsOn(":launcher:base:connector:shadowJar")
}

tasks.named("startScripts") {
    dependsOn(":launcher:base:connector:shadowJar")
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    mergeServiceFiles()
    archiveFileName.set("connector.jar")
    dependsOn(distTar, distZip)
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

