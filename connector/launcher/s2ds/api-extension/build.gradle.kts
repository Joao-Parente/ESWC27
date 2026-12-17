
plugins {
    `java-library`
    id("application")
}

dependencies {
    implementation(libs.edc.boot)
    implementation(libs.edc.connector.core)

    implementation(libs.edc.http)

    implementation(libs.jakarta.rsApi)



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

    //Alternative with SPI
    implementation("org.eclipse.edc:control-plane-spi:0.10.1")
    implementation("org.eclipse.edc:contract-negotiation-api:0.1.1")  // or correct version for 0.10.1
    runtimeOnly("org.eclipse.edc:control-plane-contract:0.10.1")

}
