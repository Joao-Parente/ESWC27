/*
 *  Copyright (c) 2022 Fraunhofer Institute for Software and Systems Engineering
 *
 *  This program and the accompanying materials are made available under the
 *  terms of the Apache License, Version 2.0 which is available at
 *  https://www.apache.org/licenses/LICENSE-2.0
 *
 *  SPDX-License-Identifier: Apache-2.0
 *
 *  Contributors:
 *       Fraunhofer Institute for Software and Systems Engineering - initial API and implementation
 *
 */

rootProject.name = "ESWC27-CONNECTOR"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        mavenLocal()
    }
}

// connector base
include(":launcher:base:connector")

// ds2c
include(":launcher:ds2c:api-extension")
include(":launcher:ds2c:ds2c-persistance")

// federated catalog
include(":launcher:federated-catalog:fc-00-basic:federated-catalog-base")
include(":launcher:federated-catalog:fc-00-basic:fixed-node-resolver")
include(":launcher:federated-catalog:fc-01-embedded:fc-connector")
include(":launcher:federated-catalog:fc-02-standalone:standalone-fc")
include(":launcher:federated-catalog:fc-03-static-node-directory:target-node-resolver")
include(":launcher:federated-catalog:fc-03-static-node-directory:standalone-fc-with-node-resolver")
include(":launcher:federated-catalog:fc-03-static-node-directory:embedded-fc-with-node-resolver")




// policy
include(":launcher:policy-01-policy-enforcement:policy-functions")



// s2ds
include(":launcher:s2ds:api-extension")
include(":launcher:s2ds:asset2item")
include("launcher:s2ds:base")

