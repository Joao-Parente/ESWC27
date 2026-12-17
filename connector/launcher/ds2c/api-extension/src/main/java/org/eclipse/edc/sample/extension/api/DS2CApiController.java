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

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.edc.connector.controlplane.services.spi.asset.AssetService;
import org.eclipse.edc.connector.controlplane.services.spi.contractdefinition.ContractDefinitionService;
import org.eclipse.edc.connector.controlplane.services.spi.policydefinition.PolicyDefinitionService;
import org.eclipse.edc.sample.extension.api.utils.InternalItemRepresentation;
import org.eclipse.edc.sample.extension.api.utils.UtilToCopernicusResponse;
import org.eclipse.edc.spi.monitor.Monitor;

import java.io.IOException;
import java.util.List;

@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
@Path("/")
public class DS2CApiController {

    private final Monitor monitor;
    private final CopernicusToDS copernicusToDS;
    private final SimpleSPI simpleSPI;


    ContractDefinitionService contractDefinitionService;

    public DS2CApiController(Monitor monitor, AssetService assetService, PolicyDefinitionService policyDefinitionService, ContractDefinitionService contractDefinitionService, String endpoint) {
        this.monitor = monitor;
        this.copernicusToDS = new CopernicusToDS(monitor, endpoint);
        this.simpleSPI = new SimpleSPI(monitor, assetService, policyDefinitionService, contractDefinitionService);

    }


    @GET
    @Path("ds2c")
    public Response ds2c() {
        List<InternalItemRepresentation> internalItemRepresentationList = null;
        int ignored=0;
        List<String> error=null;
        List<String> col_ok=null;
        try {
            UtilToCopernicusResponse allItems = copernicusToDS.allItems();
            internalItemRepresentationList = allItems.getIir_list();
            ignored = allItems.getIgnored();
            error = allItems.getCollections_error();
            col_ok = allItems.getCollections_ok();
        }catch (IOException e){
        monitor.severe("Retrieving data from stac catalog " + e);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Retrieving data from stac catalog " + e)
                .build();
        }

        String asset_href="DS2C Items#"+ internalItemRepresentationList.size() +" \n Collections= [  " ;
        for (String o : col_ok){
            asset_href +=  o +",";
        }
        asset_href+="]\n";

        asset_href += "Items Ignored=" + ignored +
                " \nCollection Error=[\n ";
        for (String e : error){
            asset_href += "         " + e +"\n";
        }
        asset_href+="]\n";

        simpleSPI.init();
        for( InternalItemRepresentation iir : internalItemRepresentationList){
            simpleSPI.createAll(iir);
            asset_href+="\n " + iir.getAssetID() + "\n       " + iir.getHref();
        }

        return Response.ok().entity(asset_href).build();
    }



}