package org.eclipse.edc.sample.extension.event.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.eclipse.edc.spi.monitor.Monitor;

import javax.naming.NameAlreadyBoundException;
import java.io.IOException;

public class StacAPIImplRequests {
    public Monitor monitor;

    public StacAPIImplRequests(Monitor monitor){
        this.monitor = monitor;
    }


    public boolean existsCollection(String collection){
        monitor.info("[StacAPIImpl-existsCollection] - collection: " + collection);

        String url = WellKnowProperties.STAC_API + "/collections/"+collection;
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);


        try {
            simpleHTTP.doGet();
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();

            switch (status_code){
                case 200:
                    return true;

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
        return false;
    }


    public void createCollection(String collection) throws NameAlreadyBoundException {
        monitor.info("[StacAPIImpl-createCollection] - collection: " + collection);

        String url = WellKnowProperties.STAC_API + "/collections";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);


        String body= "{\n" +
                "    \"type\": \"Collection\",\n" +
                "    \"stac_version\": \"1.0.0\",\n" +
                "    \"id\": \""+ collection+"\",\n" +
                "    \"description\": \"My test collection description\",\n" +
                "    \"license\": \"mylicense\",\n" +
                "    \"extent\": {\n" +
                "        \"spatial\": {\n" +
                "            \"bbox\": [\n" +
                "                [\n" +
                "                    -180,\n" +
                "                    -90,\n" +
                "                    180,\n" +
                "                    90\n" +
                "                ]\n" +
                "            ]\n" +
                "        },\n" +
                "        \"temporal\": {\n" +
                "            \"interval\": [\n" +
                "                [\n" +
                "                    null,\n" +
                "                    null\n" +
                "                ]\n" +
                "            ]\n" +
                "        }\n" +
                "    },\n" +
                "    \"links\": []\n" +
                "}";
        try {
            simpleHTTP.doPost(body);
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();

            switch (status_code){
                case 201:
                    break;

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    throw new NameAlreadyBoundException("collection");


            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
    }


    public void addItem(String stac_item) throws NameAlreadyBoundException, JsonProcessingException {
        String url = WellKnowProperties.STAC_API + "/collections/"+WellKnowProperties.STAC_API_COLLECTION+"/items";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);


        try {
            simpleHTTP.doPost(stac_item);
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();

            switch (status_code){
                case 201:
                    monitor.info("[StacAPIImpl-addItem] - created item: " + stac_item);
                    break;

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    throw new NameAlreadyBoundException("Item");


            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }

    }

}
