package org.eclipse.edc.sample.extension.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kraftek.stac.core.STACClient;
import com.kraftek.stac.core.model.*;
import com.kraftek.stac.core.model.Collection;
import org.eclipse.edc.sample.extension.api.utils.*;
import org.eclipse.edc.spi.monitor.Monitor;
import org.jetbrains.annotations.TestOnly;


import java.io.IOException;
import java.net.MalformedURLException;
import java.util.*;
import java.util.Properties;

public class CopernicusToDS {

    private Monitor monitor;


    private String  endpoint;


    public CopernicusToDS(Monitor monitor, String endpoint) {
        this.monitor = monitor;
        this.endpoint = endpoint;
    }


    public static ObjectMapper getObjectMapper(){
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }


    public UtilToCopernicusResponse fromCollections(List<String> collections) throws IOException {
        List<InternalItemRepresentation> res = new ArrayList<>();

        int ignored =0;
        List<String> collections_error = new ArrayList<>();
        List<String> collections_ok = new ArrayList<>();

        int limit_it =0;
        int limit_MAX =WellKnowProperties.LIMIT_COPERNICUS;
        int limit_col_MAX = WellKnowProperties.LIMIT_PERCOLLECTION;
        int limit_item_MAX = WellKnowProperties.LIMIT_PERITEM;

        STACClient client = new STACClient(endpoint, null);

        Catalog catalog = client.getCatalog();

        for (String c : collections){
            Collection collection = client.getCollection(c);


            int parsed = 0;
            int limit_col_it =0;

            try {

                ItemCollection results = client.search(collection.getId(), new HashMap<>());
                List<Item> features = results.getFeatures();
                for (Item item : features) {


                    int limit_item_it = 0;

                    for (Map.Entry<String, Asset> entry : item.getAssets().entrySet()) {
                        String key = entry.getKey();
                        Asset value = entry.getValue();
                        String id = collection.getId() + ":" + item.getId() + ":" + key + ":" + UUID.randomUUID();

                        try {
                            res.add(assetToIIR(id,value,collection.getId(),item, catalog));
                            parsed++;

                            if (limit_item_it++>=limit_item_MAX) break;
                            if (limit_col_it++>=limit_col_MAX) break;
                            if (limit_it++>=limit_MAX) break;
                        }
                        catch (JsonMappingException | AssetNoHrefException e){
                            ignored++;
                        }

                    }
                    //for every item in a collection
                    if (limit_col_it>=limit_col_MAX) break;
                    if (limit_it>=limit_MAX) break;


                }
                if (limit_it>=limit_MAX) break;

                collections_ok.add(collection.getId());
                //if (limit_it>=limit_MAX) break;
                // for every collection in allcollections of a catalog
            }catch (IOException e){
                //used to be only JsonMappingException
                // but Server returned HTTP response code: 504 for URL: https://stac.dataspace.copernicus.eu/v1//collections/sentinel-1-slc/items
                collections_error.add(collection.getId()+ " - " + e.getMessage());
                monitor.severe(e.getMessage());
                monitor.severe(e.getMessage());
                e.printStackTrace();
            }
            monitor.info("Parsed " + parsed +" from collection:" + c);
        }
        return new UtilToCopernicusResponse(res,ignored,collections_error,collections_ok);
    }

    public List<String> getCollections() throws IOException {
        List<String> res = new ArrayList<>();
        STACClient client = new STACClient(endpoint, null);
        CollectionList list = client.listCollections();
        for (Collection collection : list.getCollections()) {
            res.add(collection.getId());
        }
        return res;
    }

    /* Copernicus to DS */


    // only
    // Why?
    // ccm-optical,         ccm-sar,         clms_ba_global_300m_daily_v3_cog,         clms_ba_global_300m_daily_v3_nc,         clms_ba_global_300m_daily_v4_cog,         clms_ba_global_300m_daily_v4_nc,         clms_ba_global_300m_monthly_v3_cog,         clms_ba_global_300m_monthly_v3_nc,         clms_ba_global_300m_monthly_v4_cog,         clms_ba_global_300m_monthly_v4_nc
   // hwre is sentinel? is it doing only page 0.....
    public UtilToCopernicusResponse allItems() throws IOException {
        List<InternalItemRepresentation> res = new ArrayList<>();

        int ignored =0;

        List<String> collections_error = new ArrayList<>();
        List<String> collections_ok = new ArrayList<>();

        int limit_it =0;
        int limit_MAX =WellKnowProperties.LIMIT_COPERNICUS;
        int limit_col_MAX = WellKnowProperties.LIMIT_PERCOLLECTION;
        int limit_item_MAX = WellKnowProperties.LIMIT_PERITEM;


        STACClient client = new STACClient(endpoint, null);

        Catalog catalog = client.getCatalog();
        CollectionList list = client.listCollections();


        for (Collection collection : list.getCollections()) {
            int parsed =0;
            int limit_col_it =0;
            try {
                ItemCollection itemCollection = client.listItems(collection.getId());
                for (Item item : itemCollection.getFeatures()) {


                    int limit_item_it = 0;

                    for (Map.Entry<String, Asset> entry : item.getAssets().entrySet()) {
                        String key = entry.getKey();
                        Asset value = entry.getValue();
                        String id = collection.getId() + ":" + item.getId() + ":" + key + ":" + UUID.randomUUID();

                        try {


                            res.add(assetToIIR(id,value, collection.getId(),item, catalog));
                            parsed++;

                            if (limit_item_it++>=limit_item_MAX) break;
                            if (limit_col_it++>=limit_col_MAX) break;
                            if (limit_it++>=limit_MAX) break;
                        }
                        catch (JsonMappingException | AssetNoHrefException e){
                            ignored++;
                        }
                        //for every asset in a item

                    }
                    //for every item in a collection
                    if (limit_col_it>=limit_col_MAX) break;
                    if (limit_it>=limit_MAX) break;


                }
            if (limit_it>=limit_MAX) break;

            collections_ok.add(collection.getId());

            // for every collection in allcollections of a catalog
            }catch (IOException e){
                //used to be only JsonMappingException for listitems(collection id)
                // but Server returned HTTP response code: 504 for URL: https://stac.dataspace.copernicus.eu/v1//collections/sentinel-1-slc/items
                collections_error.add(collection.getId()+ " - " + e.getMessage());
                monitor.severe(e.getMessage());
            }
            monitor.info("Parsed " + parsed +" from collection:" + collection.getId());
        }
        monitor.debug("Ignored Items=" + ignored + " Error Collections= " + collections_error);
        return new UtilToCopernicusResponse(res,ignored,collections_error,collections_ok);
    }




    public class AssetNoHrefException extends RuntimeException {
        public AssetNoHrefException(){}
        public AssetNoHrefException(String message) {
            super(message);
        }

        public AssetNoHrefException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public InternalItemRepresentation assetToIIR(String id, Asset value, String collection, Item item, Catalog landpage) throws JsonProcessingException,AssetNoHrefException {

        String href = value.getHref();

        if (href == null) {
            //ignored++;
            monitor.severe("Ignoring item " + id + "href is null");
            throw new AssetNoHrefException(id);
        } else {

            Properties properties = new Properties();


            properties.put("stac:participant_protocol",WellKnowProperties.MYCONNECTOR_PROTOCOL);
            properties.put("stac:participant_id",WellKnowProperties.PARTICIPANT_ID);
            properties.put("stac:queryables",WellKnowProperties.STAC_CATALOG +"/queryables");



            properties.put("stac:landpage",getObjectMapper().writeValueAsString(landpage));
            properties.put("stac:itemraw",getObjectMapper().writeValueAsString(item));

            // properties must look like a namespaced IRI, e.g. mycompany:prop. otherwise SPI doesnt serialize it
            //properties.put("stacitem:raw", getObjectMapper().writeValueAsString(value));
            properties.put("stac:assetraw", getObjectMapper().writeValueAsString(value));
            properties.put("data:type", "stac");
            properties.put("data:href", href);
            properties.put("data:mediatype", value.getType());


            monitor.debug(" STACITEM RAW       " + getObjectMapper().writeValueAsString(value));



            properties.put("data:roles:", value.getRoles().toString());

            DSDatatype dsDatatype = DSDatatype.UNKNOWN;
            if (href.contains("s3://")) {
                dsDatatype = DSDatatype.S3;
                UtilS3Transfer utilS3Transfer = new UtilS3Transfer(href);
                properties.put("s3:bucket",utilS3Transfer.bucketName);
                properties.put("s3:objectname",utilS3Transfer.objectName);
            }
            else if (href.contains("https://") || href.contains("http://") ) {
                dsDatatype = DSDatatype.HTTP;
            }
            properties.put("data:datatype",dsDatatype.toString());
            properties.put("data:collection", collection);

            return new InternalItemRepresentation(id, href, properties, dsDatatype);
        }

    }



    /** Get Token to ODE data **/
    public static String getToken() throws IOException {
        SimpleHTTP simpleHTTP = new SimpleHTTP("https://identity.dataspace.copernicus.eu/auth/realms/CDSE/protocol/openid-connect/token", null);
        simpleHTTP.doLogin(WellKnowProperties.COPERNICUS_USERNAME_TOKEN,WellKnowProperties.COPERNICUS_PASSWORD_TOKEN);

        String res = simpleHTTP.getResponseAsString();
        JsonNode resJson = UtilsJson.getObjectMapper().readTree(res);
        return resJson.get("access_token").asText();
    }








}
