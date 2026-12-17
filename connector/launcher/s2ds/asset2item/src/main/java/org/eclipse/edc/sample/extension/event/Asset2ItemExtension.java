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

package org.eclipse.edc.sample.extension.event;


import org.eclipse.edc.connector.controlplane.asset.spi.event.AssetCreated;
import org.eclipse.edc.connector.controlplane.services.spi.asset.AssetService;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.sample.extension.event.utils.WellKnowProperties;
import org.eclipse.edc.spi.event.EventRouter;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.system.configuration.Config;


public class Asset2ItemExtension implements ServiceExtension {


    @Inject
    EventRouter eventRouter;

    @Inject
    AssetService assetService;


    @Override
    public void initialize(ServiceExtensionContext context) {

        //Monitor
        Monitor monitor = context.getMonitor();


        // Configs - WellKnowProperties
        Config config = context.getConfig();
        loadWellKnowProperties(monitor,config);



        monitor.info(" 🥲 I'm  " + WellKnowProperties.MYCONNECTOR + " with an Asset2ItemExtension Extension 🥲");
        monitor.info(WellKnowProperties.getProperties());


        //testing SPI
        eventRouter.register(AssetCreated.class, new AssetListener(monitor,assetService, new Asset2ItemImpl(monitor), new StacAPIImpl(monitor)));







    }

    public void loadWellKnowProperties(Monitor monitor,Config config){
        //MYCONNECTOR
        WellKnowProperties.MYCONNECTOR = "http://localhost:" + config.getString("web.http.management.port");

        //MYCONNECTOR_PROTOCOL
        WellKnowProperties.MYCONNECTOR_PROTOCOL = "http://localhost:" + config.getString("web.http.protocol.port");


        //PROXY_CONSUMER_CONNECTOR
        WellKnowProperties.PROXY_CONSUMER_CONNECTOR =  config.hasKey("a2i.proxy.consumer") ?
                config.getString("a2i.proxy.consumer") : null;

        //STAC_API
        WellKnowProperties.STAC_API =config.hasKey("a2i.stac.api") ?
                config.getString("a2i.stac.api") : null;

        //STAC_API_COLLECTION
        WellKnowProperties.STAC_API_COLLECTION =config.hasKey("a2i.stac.collection") ?
                config.getString("a2i.stac.collection") : null;

    }

}