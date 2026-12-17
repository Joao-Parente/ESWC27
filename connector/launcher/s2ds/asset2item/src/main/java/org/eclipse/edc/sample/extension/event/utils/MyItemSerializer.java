package org.eclipse.edc.sample.extension.event.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.kraftek.stac.core.model.Asset;
import com.kraftek.stac.core.model.Item;
import com.kraftek.stac.core.model.Link;
import org.eclipse.edc.sample.extension.event.utils.MyItem;


import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class MyItemSerializer extends StdSerializer<MyItem> {


    public MyItemSerializer() {
        this(null);
    }
    public MyItemSerializer(Class<MyItem> t) {
        super(t);
    }


    @Override
    public void serialize(MyItem myvalue, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        Item value = myvalue.getItem();

        jgen.writeStartObject();
        jgen.writeStringField("stac_version", value.getStac_version());
        jgen.writeStringField("type", value.getType().toString());
        jgen.writeStringField("id",value.getId());

        jgen.writeObjectField("bbox",value.getBbox());

        jgen.writeObjectFieldStart("geometry");
        jgen.writeObjectField("type",value.getGeometry().getType().toString());
        jgen.writeObjectField("coordinates",value.getGeometry().getCoordinates());
        jgen.writeEndObject();
        jgen.writeArrayFieldStart("links");
        if (value.getLinks()!=null){
            for (Link l: value.getLinks()){
                jgen.writeStartObject();
                jgen.writeStringField("rel",l.getRel());
                jgen.writeStringField("type",l.getType());
                jgen.writeStringField("href",l.getHref());
                jgen.writeEndObject();

            }
        }
        jgen.writeEndArray();

        jgen.writeObjectFieldStart("properties");
        jgen.writeObjectField("datetime", value.getDatetime().format( DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'")));
        jgen.writeEndObject();

        //TODO extensions OR maybe just ignore
        //jgen.writeObjectField("extensions",value.getExtensions());


        // Asset DS2C
        //TODO extensions OR maybe just ignore
        jgen.writeObjectFieldStart("assets");
        jgen.writeObjectFieldStart("DS2C");
        jgen.writeStringField("title", "Stac to dataspace");
        jgen.writeStringField("type","text/plain");
        jgen.writeStringField("description","Download through a S2DS connector");
        jgen.writeStringField("href", myvalue.getS2DSHref());
        jgen.writeObjectField("roles", List.of("data"));
        jgen.writeEndObject();

        Map<String, Asset> map = value.getAssets();
        for (Map.Entry<String, Asset> entry : map.entrySet()) {

            String asset_name = entry.getKey();
            Asset asset = entry.getValue();

            jgen.writeObjectFieldStart(asset_name);
            //TODO extensions OR maybe just ignore
            jgen.writeStringField("title",asset.getTitle());
            jgen.writeStringField("type",asset.getType());
            jgen.writeStringField("description",asset.getDescription());
            jgen.writeStringField("href",asset.getHref());
            jgen.writeObjectField("roles",asset.getRoles());
            jgen.writeEndObject();
        }
        jgen.writeEndObject();



        jgen.writeEndObject();

    }
}
