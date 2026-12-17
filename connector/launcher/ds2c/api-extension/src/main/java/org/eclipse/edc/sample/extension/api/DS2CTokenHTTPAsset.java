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
import org.eclipse.edc.sample.extension.api.utils.DSDatatype;
import org.eclipse.edc.sample.extension.api.utils.InternalItemRepresentation;
import org.eclipse.edc.spi.monitor.Monitor;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
@Path("/")
public class DS2CTokenHTTPAsset {

    private final Monitor monitor;
    private final SimpleSPI simpleSPI;


    ContractDefinitionService contractDefinitionService;

    public DS2CTokenHTTPAsset(Monitor monitor, AssetService assetService, PolicyDefinitionService policyDefinitionService, ContractDefinitionService contractDefinitionService) {
        this.monitor = monitor;
        this.simpleSPI = new SimpleSPI(monitor, assetService, policyDefinitionService, contractDefinitionService);
    }

    @GET
    @Path("getAsset")
    public Response getAsset(@QueryParam("assetId") String assetId) {
            String res = simpleSPI.getAsset(assetId).toString();
            return Response.ok().entity(res).build();
    }

    @GET
    @Path("assetGen")
    public Response assetGen(@QueryParam("assetId") String assetId) {
        InternalItemRepresentation iir = simpleSPI.getAsset(assetId);
        iir.setDatatype(DSDatatype.R_HTTP);
        iir.getProperties().setProperty("data:datatype",iir.getDatatype().toString());

        String newAssetID = "W-token-"+ UUID.randomUUID()+ "-" +assetId;
        iir.setId(newAssetID);


        simpleSPI.createAll(iir);

        deleteAssetIn(newAssetID, 1000 * 60 * 10);// 1s -> 1min -> 10min

        return Response.ok().entity(iir.getAssetID()).build();
    }

    @DELETE
    @Path("delete")
    public Response delete(@QueryParam("assetId") String assetId) {
        simpleSPI.deleteAll(assetId);
        return Response.ok().entity(assetId).build();

    }

    public void deleteAssetIn(String newAssetID, long time){
        new java.util.Timer().schedule(
                new java.util.TimerTask() {
                    @Override
                    public void run() {
                        simpleSPI.deleteAll(newAssetID);
                    }
                },
                time

        );
    }

}