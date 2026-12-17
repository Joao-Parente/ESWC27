/*
 *  Copyright (c) 2024 Fraunhofer Institute for Software and Systems Engineering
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

package org.eclipse.edc.sample.extension.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.connector.controlplane.contract.spi.types.negotiation.ContractNegotiation;
import org.eclipse.edc.connector.controlplane.services.spi.asset.AssetService;
import org.eclipse.edc.connector.controlplane.services.spi.contractagreement.ContractAgreementService;
import org.eclipse.edc.connector.controlplane.services.spi.contractdefinition.ContractDefinitionService;
import org.eclipse.edc.connector.controlplane.services.spi.policydefinition.PolicyDefinitionService;

import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Requires;
import org.eclipse.edc.sample.extension.api.utils.WellKnowProperties;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.system.configuration.Config;
import org.eclipse.edc.web.spi.WebService;

import java.util.ArrayList;
import java.util.List;



public class DS2CExtension implements ServiceExtension {

    @Inject
    WebService webService;


    @Inject
    AssetService assetService;

    @Inject
    PolicyDefinitionService policyDefinitionService;

    @Inject
    ContractDefinitionService contractDefinitionService;



    @Override
    public void initialize(ServiceExtensionContext context) {

        //Monitor
        Monitor monitor = context.getMonitor();

        // Configs - WellKnowProperties
        Config config = context.getConfig();
        loadWellKnowProperties(monitor, config);

        // Register API
        webService.registerResource(new DS2CApiController(context.getMonitor(), assetService, policyDefinitionService, contractDefinitionService, WellKnowProperties.STAC_CATALOG));

        // Register  API generate http asset with valid bearer token
        webService.registerResource(new DS2CTokenHTTPAsset(context.getMonitor(), assetService, policyDefinitionService, contractDefinitionService));



        String myconnector = "http://localhost:" + config.getString("web.http.management.port");
        context.getMonitor().info(" 🐖 I'm  " + myconnector + " with an DS2CExtension🐖");
        monitor.info(WellKnowProperties.getProperties());



    }

    public void loadWellKnowProperties(Monitor monitor,Config config) {
        //MYCONNECTOR
        WellKnowProperties.MYCONNECTOR = "http://localhost:" + config.getString("web.http.management.port");

        // API for generation of asset
        WellKnowProperties.MYCONNECTOR_HTTP = "http://localhost:" + config.getString("web.http.port");


        //for queryables  and catalog request
        WellKnowProperties.MYCONNECTOR_ID = config.getString("edc.participant.id");
        WellKnowProperties.MYCONNECTOR_PROTOCOL = config.getString("edc.dsp.callback.address");


        //STAC_CATALOG

        WellKnowProperties.STAC_CATALOG = config.getString("ds2c.catalogs");

        WellKnowProperties.S3_URI = config.getString("ds2c.s3.uri");


        WellKnowProperties.PARTICIPANT_ID = config.getString("edc.participant.id");

        WellKnowProperties.LIMIT_COPERNICUS = config.getInteger("ds2c.limit.copernicus");

        WellKnowProperties.LIMIT_PERCOLLECTION = config.getInteger("ds2c.limit.percollection");

        WellKnowProperties.LIMIT_PERITEM = config.getInteger("ds2c.limit.peritem");


        WellKnowProperties.COPERNICUS_USERNAME_TOKEN = config.getString("ds2c.user.copernicus");
        WellKnowProperties.COPERNICUS_PASSWORD_TOKEN = config.getString("ds2c.pw.copernicus");
    }


    }