package org.eclipse.edc.sample.extension.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.eclipse.edc.connector.controlplane.asset.spi.domain.Asset;
import org.eclipse.edc.connector.controlplane.services.spi.asset.AssetService;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.sample.extension.event.utils.WellKnowProperties;
import org.eclipse.edc.spi.constants.CoreConstants;
import org.eclipse.edc.spi.event.Event;
import org.eclipse.edc.spi.event.EventEnvelope;
import org.eclipse.edc.spi.event.EventSubscriber;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.connector.controlplane.asset.spi.event.AssetCreated;

import javax.naming.NameAlreadyBoundException;
import java.util.List;
import java.util.Map;
import java.util.Properties;


public class AssetListener implements EventSubscriber {

    private final Monitor monitor;

    private AssetService assetService;

    private Asset2Item asset2item;
    private StacAPI stacApi;


    public AssetListener(Monitor monitor, AssetService assetService,Asset2Item asset2Item, StacAPI stacApi) {
        this.monitor = monitor.withPrefix(this.getClass().getSimpleName());
        this.assetService = assetService;
        this.asset2item = asset2Item;
        this.stacApi = stacApi;

    }



    @Override
    public <E extends Event> void on(EventEnvelope<E> envelope) {
        if (envelope.getPayload() instanceof AssetCreated event) {
            String id = event.getAssetId();
            monitor.info("Detected asset created : " + id);

            // get assset information
            Asset asset = assetService.findById(id);

            Map<String,Object> properties = asset.getProperties();
            if(properties.containsKey(WellKnowProperties.ASSET_METADATA_EXT_KEY)){


                monitor.info("Asset is eligible for A2I : " + id);

                String  ds2c_properties = (String) properties.get(WellKnowProperties.ASSET_METADATA_EXT_KEY);
                monitor.debug(ds2c_properties);


                //logs
                try {
                    monitor.debug("Properties of the asset: "+ new ObjectMapper().writeValueAsString(asset.getProperties()));
                    monitor.debug("Properties that im iterested on DS2C: "+ ds2c_properties);
                }catch (Exception e){
                    monitor.debug(e.toString());
                    e.printStackTrace();
                }

                // desserialize the item inside properties of the data space asset, and add to the STAC catalog
                try{
                    String stac_item = asset2item.convert(ds2c_properties, id);
                    stacApi.addItem(stac_item);
                }
                catch (Exception e){
                    monitor.debug(e.toString());
                    e.printStackTrace();
                 }
            }
        }
    }
}
