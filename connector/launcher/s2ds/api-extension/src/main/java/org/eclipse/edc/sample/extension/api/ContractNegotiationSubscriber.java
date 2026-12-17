package org.eclipse.edc.sample.extension.api;


import org.eclipse.edc.connector.controlplane.contract.spi.event.contractnegotiation.ContractNegotiationFinalized;
import org.eclipse.edc.spi.event.Event;
import org.eclipse.edc.spi.event.EventEnvelope;
import org.eclipse.edc.spi.event.EventSubscriber;
import org.eclipse.edc.connector.controlplane.contract.spi.negotiation.store.ContractNegotiationStore;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

public class ContractNegotiationSubscriber implements EventSubscriber {

    private final ContractNegotiationStore store;

    public final ConcurrentHashMap<String, CompletableFuture<String>> pendingNegotiations;

    public ContractNegotiationSubscriber(ContractNegotiationStore store) {
        this.store = store;
        this.pendingNegotiations = new ConcurrentHashMap<>();
    }

    // register a pending negotiation to wait for
    public CompletableFuture<String> waitForFinalized(String negotiationId) {
        CompletableFuture<String> future = new CompletableFuture<>();
        pendingNegotiations.put(negotiationId, future);
        return future;
    }

    @Override
    public void on(EventEnvelope event) {
        if (event.getPayload() instanceof ContractNegotiationFinalized finalized) {
            handleFinalized(finalized);
        }
    }

    private void handleFinalized(ContractNegotiationFinalized event) {
        String negotiationId = event.getContractNegotiationId();
        CompletableFuture<String> future = pendingNegotiations.remove(negotiationId);

        if (future != null) {
            var negotiation = store.findById(negotiationId);
            if (negotiation != null && negotiation.getContractAgreement() != null) {
                future.complete(negotiation.getContractAgreement().getId());
            } else {
                future.completeExceptionally(new RuntimeException("Negotiation or agreement not found"));
            }
        }
    }
}
