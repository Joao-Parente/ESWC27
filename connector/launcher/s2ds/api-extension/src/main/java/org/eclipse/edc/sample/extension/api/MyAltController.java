package org.eclipse.edc.sample.extension.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.SneakyThrows;
import org.eclipse.edc.connector.controlplane.catalog.spi.Catalog;
import org.eclipse.edc.connector.controlplane.catalog.spi.CatalogRequest;
import org.eclipse.edc.connector.controlplane.catalog.spi.Dataset;
import org.eclipse.edc.connector.controlplane.contract.spi.event.contractnegotiation.ContractNegotiationFinalized;
import org.eclipse.edc.connector.controlplane.contract.spi.negotiation.ConsumerContractNegotiationManager;
import org.eclipse.edc.connector.controlplane.contract.spi.negotiation.store.ContractNegotiationStore;
import org.eclipse.edc.connector.controlplane.contract.spi.types.agreement.ContractAgreement;
import org.eclipse.edc.connector.controlplane.contract.spi.types.negotiation.ContractNegotiation;
import org.eclipse.edc.connector.controlplane.contract.spi.types.negotiation.ContractRequest;
import org.eclipse.edc.connector.controlplane.contract.spi.types.offer.ContractOffer;
import org.eclipse.edc.connector.controlplane.services.spi.catalog.CatalogService;
import org.eclipse.edc.connector.controlplane.transfer.spi.TransferProcessManager;
import org.eclipse.edc.connector.controlplane.transfer.spi.event.TransferProcessStarted;
import org.eclipse.edc.connector.controlplane.transfer.spi.store.TransferProcessStore;
import org.eclipse.edc.connector.controlplane.transfer.spi.types.TransferRequest;
import org.eclipse.edc.policy.model.Action;
import org.eclipse.edc.policy.model.Permission;
import org.eclipse.edc.policy.model.Policy;
import org.eclipse.edc.sample.extension.api.messages.in.EndPointAuthorizationResponse;
import org.eclipse.edc.sample.extension.api.messages.in.FetchCatalogResponse;
import org.eclipse.edc.sample.extension.api.messages.out.NegotiateContractRequest;
import org.eclipse.edc.sample.extension.api.utils.SimpleHTTP;
import org.eclipse.edc.sample.extension.api.utils.TemporaryFile;
import org.eclipse.edc.spi.event.EventRouter;
import org.eclipse.edc.spi.event.EventSubscriber;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.query.QuerySpec;
import org.eclipse.edc.spi.response.StatusResult;
import org.eclipse.edc.spi.system.ServiceExtensionContext;
import org.eclipse.edc.spi.types.TypeManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.eclipse.edc.sample.extension.api.utils.UtilsJson.getObjectMapper;


@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
@Path("/")
public class MyAltController {


    private final Monitor monitor;
    //To fetch catalog
    private final DataspaceOperations dataspaceOperations;


    private ServiceExtensionContext context;

    private  EventRouter eventRouter;



    CatalogService catalogService;

    ConsumerContractNegotiationManager consumerContractNegotiationManager;

    TransferProcessManager transferProcessManager;
    StartTransferSubscriber startTransferSubscriber;

    ContractNegotiationSubscriber contractNegotiationSubscriber;

    public MyAltController(Monitor monitor, ServiceExtensionContext context, EventRouter eventRouter, ConsumerContractNegotiationManager consumerContractNegotiationManager, TransferProcessManager transferProcessManager) {
        this.monitor = monitor;
        this.dataspaceOperations = new DataspaceOperations(monitor);
        this.context = context;
        this.eventRouter =eventRouter;

        this.consumerContractNegotiationManager = consumerContractNegotiationManager;
        this.contractNegotiationSubscriber =new ContractNegotiationSubscriber(this.context.getService(ContractNegotiationStore.class));
        this.eventRouter.register(ContractNegotiationFinalized.class, this.contractNegotiationSubscriber);


        this.startTransferSubscriber = new StartTransferSubscriber(this.context.getService(TransferProcessStore.class),monitor);
        this.eventRouter.register(TransferProcessStarted.class, this.startTransferSubscriber);

        this.transferProcessManager = transferProcessManager;

        //test catalog
        catalogService = this.context.getService(CatalogService.class);

    }
    private final Map<String, CompletableFuture<String>> pendingNegotiations = new HashMap<>();

    @SneakyThrows
    @GET
    @Path("downloadv2")
    public CompletableFuture<Response> download(
            @QueryParam("counterPartyAddress") String counterPartyAddress,
            @QueryParam("assetID") String assetID,
            @QueryParam("counterPartyId") String counterPartyId) {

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
            return CompletableFuture.completedFuture(
                 Response.status(Response.Status.BAD_REQUEST)
                        .entity("Asset: " + assetID +" of provider: " + counterPartyAddress +" not found")
                        .build()
            );
        }

        // --- Build a simple USE policy ---
        Permission permission = Permission.Builder.newInstance()
                .action(Action.Builder.newInstance().type("use").build())
                .build();

        if (counterPartyId==null) counterPartyId="SAT";

        Policy policy = Policy.Builder.newInstance()
                .permission(permission)
                .assigner(counterPartyId)
                .target(assetID)
                .build();

        var offer = ContractOffer.Builder.newInstance()
                .id(negotiateContractRequest.getOfferId())
                .assetId(assetID)
                .policy(policy)
                .build();


        ContractRequest contractRequest =
                ContractRequest.Builder.newInstance()
                .contractOffer(offer)
                .counterPartyAddress(counterPartyAddress)
                .protocol("dataspace-protocol-http")
                .build();




        monitor.severe("consumerContractNegotiationManager: " + consumerContractNegotiationManager);
        //NegotiateContract
        StatusResult<ContractNegotiation> contractNegResult =
                consumerContractNegotiationManager.initiate(contractRequest);


        if (contractNegResult.succeeded()){
            monitor.info("✅ Contract Negotiation  ID: " + contractNegResult.getContent().getId());
            return
                    this.contractNegotiationSubscriber.waitForFinalized(contractNegResult.getContent().getId())
                            .thenCompose( agreementID ->{

                                //Start Transfer Process && Obtain EDR
                                TransferRequest transferRequest = TransferRequest.Builder.newInstance()
                                        .counterPartyAddress(counterPartyAddress)
                                        .contractId(agreementID)
                                        .protocol("dataspace-protocol-http")
                                        .transferType("HttpData-PULL")
                                        .build();

                                this.transferProcessManager.initiateConsumerRequest(transferRequest);
                                return this.startTransferSubscriber.waitForFinalized(agreementID);
                            })
                            .thenCompose( edr -> {
                                return CompletableFuture.completedFuture(download(edr));
                            })
                            .exceptionally( ex ->{
                                monitor.severe("Exception" + ex);
                                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                                        .entity("Exception" + ex)
                                        .build();
                            });
        }
        else{
            monitor.severe("❌ Contract Negotiation Iniation Failed: " + contractNegResult.getFailureMessages());
            return CompletableFuture.completedFuture(Response.serverError().build());
        }
    }






    @SneakyThrows
    public  Response download(EndPointAuthorizationResponse edr){

        monitor.debug("EDR: "+ getObjectMapper().writeValueAsString(edr));
        //Download
        TemporaryFile tempfile = null;
        try{
            tempfile = dataspaceOperations.downloadTo(edr,null);
        }catch (DataspaceOperations.TransferException e){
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