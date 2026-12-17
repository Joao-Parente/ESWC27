package org.eclipse.edc.sample.extension.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.eclipse.edc.connector.controlplane.contract.spi.event.contractnegotiation.ContractNegotiationFinalized;
import org.eclipse.edc.connector.controlplane.contract.spi.negotiation.store.ContractNegotiationStore;
import org.eclipse.edc.connector.controlplane.transfer.spi.event.TransferProcessStarted;
import org.eclipse.edc.connector.controlplane.transfer.spi.store.TransferProcessStore;
import org.eclipse.edc.sample.extension.api.messages.in.EndPointAuthorizationResponse;
import org.eclipse.edc.spi.event.EventEnvelope;
import org.eclipse.edc.spi.event.EventSubscriber;
import org.eclipse.edc.spi.monitor.Monitor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class StartTransferSubscriber implements EventSubscriber {

    private final Monitor monitor;

    private final TransferProcessStore store;
    public final ConcurrentHashMap<String, CompletableFuture<EndPointAuthorizationResponse>> pendingStartTransfer;

    private final String AUTHORIZATION_KEY = "https://w3id.org/edc/v0.0.1/ns/authorization";
    private final String ENDPOINT_KEY = "https://w3id.org/edc/v0.0.1/ns/endpoint";

    public StartTransferSubscriber(TransferProcessStore store, Monitor monitor) {
        this.store = store;
        this.pendingStartTransfer = new ConcurrentHashMap<>();
        this.monitor = monitor;
    }

    // register a pending negotiation to wait for
    @SneakyThrows
    public CompletableFuture<EndPointAuthorizationResponse> waitForFinalized(String agreementID) {
        CompletableFuture<EndPointAuthorizationResponse> future = new CompletableFuture<>();
        pendingStartTransfer.put(agreementID, future);
        return future;
    }

    @Override
    public void on(EventEnvelope event) {
        if (event.getPayload() instanceof TransferProcessStarted finalized) {
            handleFinalized(finalized);
        }
    }

    @SneakyThrows
    private void handleFinalized(TransferProcessStarted event) {
        String contractId = event.getContractId();
        CompletableFuture<EndPointAuthorizationResponse> future = pendingStartTransfer.remove(contractId);
        monitor.debug(new ObjectMapper().writeValueAsString(event));

        if(future !=null){

            EndPointAuthorizationResponse edr =
                    new EndPointAuthorizationResponse(
                            event.getDataAddress().getProperties().get(AUTHORIZATION_KEY).toString(),
                            event.getDataAddress().getProperties().get(ENDPOINT_KEY).toString());
            future.complete(edr);
        }

    }

}
