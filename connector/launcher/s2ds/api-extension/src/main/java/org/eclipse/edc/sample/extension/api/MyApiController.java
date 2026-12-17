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
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.SneakyThrows;
import org.eclipse.edc.sample.extension.api.messages.in.*;
import org.eclipse.edc.sample.extension.api.messages.out.NegotiateContractRequest;
import org.eclipse.edc.sample.extension.api.messages.out.StartTransferRequest;
import org.eclipse.edc.sample.extension.api.utils.TemporaryFile;
import org.eclipse.edc.sample.extension.api.utils.WellKnowProperties;
import org.eclipse.edc.spi.monitor.Monitor;

import org.eclipse.edc.sample.extension.api.DataspaceOperations.ContractNegotiationException;
import org.eclipse.edc.sample.extension.api.DataspaceOperations.TransferException;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.NoSuchElementException;

import static org.eclipse.edc.sample.extension.api.utils.UtilsJson.getObjectMapper;

@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
@Path("/")
public class MyApiController {

    private final Monitor monitor;
    private final DataspaceOperations dataspaceOperations;


    public MyApiController(Monitor monitor) {
        this.monitor = monitor;
        this.dataspaceOperations = new DataspaceOperations(monitor);
    }


    @GET
    @Path("fccatalog")
    public Response fcCatalog() throws JsonProcessingException {
        monitor.info("📡 fccatalog");
        List<FetchCatalogResponse> fetchCatalogResponseList = dataspaceOperations.fetchCatalog();

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("[");
        int count = 0;
        for (FetchCatalogResponse f : fetchCatalogResponseList){
            stringBuilder.append(getObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(f));
            count++;
            if (count < fetchCatalogResponseList.size()) {
                stringBuilder.append(", ");
            }
        }
        stringBuilder.append("]");
        return Response.ok().entity(stringBuilder.toString()).build();

    }


    @SneakyThrows
    @GET
    @Path("download")
    public Response download(
            @QueryParam("counterPartyAddress") String counterPartyAddress,
            @QueryParam("assetID") String assetID){

        //String counterPartyAddress ="poro";
        //String assetID ="assetid";


        //FetchCatalog
        NegotiateContractRequest negotiateContractRequest = null;

        List<FetchCatalogResponse> fetchCatalogResponseList = dataspaceOperations.fetchCatalog();
        for(FetchCatalogResponse f : fetchCatalogResponseList){
            if (f.getCounterPartyAddress().equals(counterPartyAddress)){
                try {
                    negotiateContractRequest = f.getNegotiateContractFromAssetId(assetID);
                    break;
                }
                catch (NoSuchElementException e){
                    monitor.severe("Asset: " + assetID +" not found in provider: " + counterPartyAddress);
                }
            }

        }
        if(negotiateContractRequest == null ){
            return Response.status(Response.Status.BAD_REQUEST)
                .entity("Asset: " + assetID +" of provider: " + counterPartyAddress +" not found")
                .build();
        }

        //Negotiate
        NegotiateContractResponse negotiateContractResponse = null;
        try {
            negotiateContractResponse = dataspaceOperations.negotiateContract(negotiateContractRequest);
        }catch (ContractNegotiationException e){
            monitor.severe("ContractNegotiationExecption " + e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("ContractNegotiationExecption " + e)
                    .build();
        }

        //Get ContractAgreement
        String contract_negotiation_id = negotiateContractResponse.get_id();
        ContractAgreementResponse contractAgreementResponse = null;
        int i=0;
        while(i< WellKnowProperties.NUMBER_TRIES_CONTRACT_AGREEMENT) {
            Thread.sleep(WellKnowProperties.DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT);
            i++;

            try {
                contractAgreementResponse = dataspaceOperations.getContractAgreement(contract_negotiation_id);
                if (contractAgreementResponse.isFinalized()) break;
            } catch (ContractNegotiationException e) {
                monitor.severe("ContractNegotiationExecption " + e);
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("ContractNegotiationExecption " + e)
                        .build();
            }
        }
        if (contractAgreementResponse==null ||
                (contractAgreementResponse.isFinalized() == false)){
            monitor.severe("ContractNegotiationException: Tried 3 times to get contract agreement id but wasnt finalized");
            monitor.severe(" Last ContractAgreementResponse: " + getObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(contractAgreementResponse));
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("ContractNegotiationExecption: Getting agreement ID")
                        .build();

        }


        //Start Transfer
        String connectorID = contractAgreementResponse.getCounterPartyId();
        //String counterPartyAddress =; aldready defined
        String contract_agrement_id = contractAgreementResponse.getContractAgreementId();
        String protocol = negotiateContractRequest.getProtocol();
        String transferType = "HttpData-PULL";//negotiateContractRequest.getDcat_distribution().get(0).getDct_format().get_id();
        StartTransferRequest startTransferRequest =
                new StartTransferRequest(connectorID,counterPartyAddress,contract_agrement_id,protocol,transferType);


        StartTransferResponse startTransferResponse = null;
        try{
            startTransferResponse = dataspaceOperations.startTransfer(startTransferRequest);
        }catch (TransferException e){
            monitor.severe("TransferException StartTransfer" + e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("TransferException StartTransfer" + e)
                    .build();
        }


        //Get EDR
        String transfer_process_id = startTransferResponse.get_id();
        EndPointAuthorizationResponse endPointAuthorizationResponse = null;
        TransferException edr_exception = null;
        int j = 0;
        while(j < WellKnowProperties.NUMBER_TRIES_EDR) {
                Thread.sleep(WellKnowProperties.DELAY_BETWEEN_TRIES_EDR);
                j++;
            try{
                endPointAuthorizationResponse = dataspaceOperations.getEDR(transfer_process_id);
                break;
            }catch (TransferException e){
                edr_exception = e;
            }
        }
        if (endPointAuthorizationResponse==null){
            monitor.severe("TransferException EDR: Tried 3 times to obtain authorization");
            monitor.severe("Last Exeption: " + edr_exception);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("TransferException EDR:")
                    .build();
        }


        monitor.debug("EDR: "+ getObjectMapper().writeValueAsString(endPointAuthorizationResponse));
        //Download
        TemporaryFile tempfile = null;
        try{
             tempfile = dataspaceOperations.downloadTo(endPointAuthorizationResponse,null);
        }catch (TransferException e){
            monitor.severe("TransferException download" + e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("TransferException download" + e)
                    .build();
        }

        File file = new File(tempfile.getFilePath());



        StreamingOutput stream = output -> {
                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream os = output) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, read);
                    }
                    os.flush();
                } finally {
                    file.delete();
                }
        };


        return Response.ok(stream)
                .type(tempfile.getContentType())
                .build();

    }





}