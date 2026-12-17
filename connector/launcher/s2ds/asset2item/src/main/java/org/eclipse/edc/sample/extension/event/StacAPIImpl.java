package org.eclipse.edc.sample.extension.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.eclipse.edc.sample.extension.event.utils.SimpleHTTP;
import org.eclipse.edc.sample.extension.event.utils.StacAPIImplRequests;
import org.eclipse.edc.sample.extension.event.utils.WellKnowProperties;
import org.eclipse.edc.spi.monitor.Monitor;

import javax.naming.NameAlreadyBoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StacAPIImpl implements StacAPI {

    public Monitor monitor;

    private StacAPIImplRequests Sreq;
    boolean verified_collection_exists = false;

    public StacAPIImpl(Monitor monitor){
        this.monitor = monitor.withPrefix(this.getClass().getSimpleName());
        this.Sreq = new StacAPIImplRequests(monitor);
        if (    WellKnowProperties.STAC_API_COLLECTION == null ||
                WellKnowProperties.PROXY_CONSUMER_CONNECTOR == null ||
                WellKnowProperties.STAC_API == null
       ) throw new RuntimeException("configs null STAC_API_COLLECTION,PROXY_CONSUMER_CONNECTOR,STAC_API ");
    }


    @Override
    public void addItem(String stac_item) throws NameAlreadyBoundException, JsonProcessingException {
        monitor.info("[StacAPIImpl-addItem] - stac_item: " + stac_item);

        if (verified_collection_exists == false){

            if (Sreq.existsCollection(WellKnowProperties.STAC_API_COLLECTION) == true){
                verified_collection_exists = true;
            }
            else {
                Sreq.createCollection(WellKnowProperties.STAC_API_COLLECTION);
            }
        }
        Sreq.addItem(stac_item);
    }
}
