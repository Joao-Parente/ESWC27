plugins {
    `java-library`
    id("application")
    alias(libs.plugins.shadow)
}
repositories{
    mavenCentral().content {
        excludeModule("javax.media", "jai_core")
    }
    maven { url = uri("https://repo.osgeo.org/repository/release/") }
    maven { url = uri("https://maven.geo-solutions.it/") }
}

dependencies {

    runtimeOnly(project(":launcher:base:connector"))


    //Vault for keys of cloud
    implementation(libs.edc.vault.hashicorp)

    //With persistance
    runtimeOnly("org.eclipse.edc:sql-pool-apache-commons:0.10.1")
    implementation("org.postgresql:postgresql:42.7.7")
    implementation("org.apache.commons:commons-pool2:2.12.1")

    runtimeOnly("org.eclipse.edc:sql-core:0.10.1")
    runtimeOnly("org.eclipse.edc:transaction-datasource-spi:0.10.1")
    runtimeOnly("org.eclipse.edc:transaction-local:0.10.1")

    runtimeOnly("org.eclipse.edc:asset-index-sql:0.10.1")
    runtimeOnly("org.eclipse.edc:contract-definition-store-sql:0.10.1")
    runtimeOnly("org.eclipse.edc:policy-definition-store-sql:0.10.1")

    // DS2C
    implementation(project(":launcher:ds2c:api-extension"))
    implementation(files("../../../ds2c/api-extension/libs/stac-client-1.0.0-dep.jar"))

}

application {
    mainClass.set("$group.boot.system.runtime.BaseRuntime")
}

var distTar = tasks.getByName("distTar")
var distZip = tasks.getByName("distZip")


tasks.named("startScripts") {
    dependsOn(":launcher:base:connector:shadowJar")
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    mergeServiceFiles()
    archiveFileName.set("connector.jar")
    dependsOn(distTar, distZip)
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

