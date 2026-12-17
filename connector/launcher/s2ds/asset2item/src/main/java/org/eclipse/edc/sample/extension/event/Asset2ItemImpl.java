package org.eclipse.edc.sample.extension.event;


import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kraftek.stac.core.model.*;
import com.kraftek.stac.core.parser.ItemDeserializer;
import org.eclipse.edc.sample.extension.event.utils.MyItem;
import org.eclipse.edc.sample.extension.event.utils.MyItemSerializer;
import org.eclipse.edc.spi.monitor.Monitor;

import java.io.IOException;
import java.util.Map;


public class Asset2ItemImpl implements  Asset2Item{

    Monitor monitor;

    public Asset2ItemImpl(Monitor monitor){
        this.monitor = monitor.withPrefix(this.getClass().getSimpleName());
    }
    public String convert(String metadata_stac_item, String assetID) throws IOException {
        monitor.info("[Convert] - properties: " + metadata_stac_item);


        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());


        // Deserealize into Krafket Item
        JsonParser jsonParser = mapper.createParser(metadata_stac_item);
        Item item =new ItemDeserializer().deserialize(jsonParser,null);


        // Convert into MyItem (composed by Item) and serialize with DS2C property
        MyItem myItem = new MyItem(item,assetID);

        SimpleModule module = new SimpleModule();
        module.addSerializer(MyItem.class, new MyItemSerializer());
        mapper.registerModule(module);

        String serialized = mapper.writeValueAsString(myItem);

        return serialized;
    }



}
/*

 */