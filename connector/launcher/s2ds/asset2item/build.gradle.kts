plugins {
    id("java")
}

group = "org.example"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")



    //lombook
    compileOnly("org.projectlombok:lombok:1.18.24")
    annotationProcessor("org.projectlombok:lombok:1.18.24")


    // events + assetservice
    implementation("org.eclipse.edc:control-plane-spi:0.10.1")


    // stac libray
    implementation(files("libs/stac-client-1.0.0-dep.jar"))


    // jackson datatime
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.13.5")

    //Apache HTTP
    implementation("org.apache.httpcomponents:httpclient:4.5.14")
    implementation("com.google.guava:guava:33.5.0-jre")


    //Not found exception
    implementation(libs.jakarta.rsApi)


}

tasks.test {
    useJUnitPlatform()
}