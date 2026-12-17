
plugins {
    `java-library`
    id("application")
}


repositories{
    mavenCentral().content {
        excludeModule("javax.media", "jai_core")
    }
    maven { url = uri("https://repo.osgeo.org/repository/release/") }
    maven { url = uri("https://maven.geo-solutions.it/") }
}

dependencies {
    implementation(libs.edc.boot)
    implementation(libs.edc.connector.core)

    implementation(libs.edc.http)

    implementation(libs.jakarta.rsApi)
    implementation(project(mapOf("path" to ":launcher:policy-01-policy-enforcement:policy-functions")))


    //lombook
    compileOnly("org.projectlombok:lombok:1.18.24")
    annotationProcessor("org.projectlombok:lombok:1.18.24")
    //Velocity
    implementation("org.apache.velocity.tools:velocity-tools-generic:3.1")
    implementation("org.apache.velocity:velocity-engine-core:2.3")
    //Apache HTTP
    implementation("org.apache.httpcomponents:httpclient:4.5.14")
    implementation("com.google.guava:guava:33.5.0-jre")

    //jackson JsonDeserializer
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    //datatime
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.15.2")




    implementation("org.eclipse.edc:control-plane-spi:0.10.1")
    implementation("org.eclipse.edc:data-address-http-data-spi:0.10.1")


    // Stac client https://github.com/kraftek/stac
    //implementation("com.kraftek:stac-client:1.0.5-gael") Reqires login now... So building now from git
    implementation(files("libs/stac-client-1.0.0-dep.jar"))
    implementation("org.geotools:gt-http:26.1.01")


    //for edc constants
    implementation("org.eclipse.edc:core-spi:0.10.1")

}
