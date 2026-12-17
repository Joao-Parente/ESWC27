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


import org.eclipse.edc.connector.controlplane.contract.spi.negotiation.ConsumerContractNegotiationManager;
import org.eclipse.edc.connector.controlplane.transfer.spi.TransferProcessManager;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.sample.extension.api.utils.WellKnowProperties;
import org.eclipse.edc.spi.event.EventRouter;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.system.configuration.Config;
import org.eclipse.edc.web.spi.WebService;

public class S2DSExtension implements ServiceExtension {

    @Inject
    WebService webService;


    @Inject
    EventRouter eventRouter;

    @Inject
    ConsumerContractNegotiationManager consumerContractNegotiationManager;
    @Inject
    TransferProcessManager transferProcessManager;
    @Override
    public void initialize(ServiceExtensionContext context) {

        //Monitor
        Monitor monitor = context.getMonitor();


        // Configs - WellKnowProperties
        Config config = context.getConfig();
        loadWellKnowProperties(monitor,config);


        //Register API
        webService.registerResource(new MyApiController(monitor));

        monitor.info("🐅 I'm  " + WellKnowProperties.MYCONNECTOR + " with an S2DSExtension 🐅");
        monitor.info(WellKnowProperties.getProperties());


        //testing SPI
        webService.registerResource(new MyAltController(monitor,
                context,
                eventRouter,
                consumerContractNegotiationManager,
                transferProcessManager));

    }

    public void loadWellKnowProperties(Monitor monitor,Config config){
        //MYCONNECTOR
        WellKnowProperties.MYCONNECTOR = "http://localhost:" + config.getString("web.http.management.port");

        //FC_ADRESS
        WellKnowProperties.FC_ADRESS =  config.hasKey("s2ds.fcaddress") ?
                config.getString("s2ds.fcaddress") : "http://localhost:39193";

        //TEMP_DIR
        WellKnowProperties.TEMP_DIR =  config.hasKey("s2ds.tempdir") ?
                config.getString("s2ds.tempdir") : "temp/";

        //NUMBER_TRIES_CONTRACT_AGREEMENT
        WellKnowProperties.NUMBER_TRIES_CONTRACT_AGREEMENT =  config.hasKey("s2ds.contractagreement.numbertries") ?
                config.getInteger("s2ds.contractagreement.numbertries") : 3;

        //DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT
        WellKnowProperties.DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT =  config.hasKey("s2ds.contractagreement.delaybetween") ?
                config.getInteger("s2ds.contractagreement.delaybetween") : 1000;

        //NUMBER_TRIES_EDR
        WellKnowProperties.NUMBER_TRIES_EDR =  config.hasKey("s2ds.edr.numbertries") ?
                config.getInteger("s2ds.edr.numbertries") : 3;

        //DELAY_BETWEEN_TRIES_EDR
        WellKnowProperties.DELAY_BETWEEN_TRIES_EDR =  config.hasKey("s2ds.edr.delaybetween") ?
                config.getInteger("s2ds.edr.delaybetween") : 1000;

    }

}