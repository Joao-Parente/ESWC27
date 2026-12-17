package org.eclipse.edc.sample.extension.event.utils;

import org.eclipse.edc.spi.constants.CoreConstants;

public class WellKnowProperties {
    public static String MYCONNECTOR;// ="http://localhost:19193";
    public static String MYCONNECTOR_PROTOCOL;// ="http://localhost:19194";
    public static String PROXY_CONSUMER_CONNECTOR;  // ="http://localhost:39193";
    public static String STAC_API;

    public static String STAC_API_COLLECTION;

    public static String ASSET_METADATA_EXT_KEY =  CoreConstants.EDC_NAMESPACE + "DS2C";

    public static String getProperties(){

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("WellKnowProperties:   ");
        stringBuilder.append(", MYCONNECTOR= ").append(MYCONNECTOR);
        stringBuilder.append(", MYCONNECTOR_PROTOCOL= ").append(MYCONNECTOR);
        stringBuilder.append(", PROXY_CONSUMER_CONNECTOR= ").append(PROXY_CONSUMER_CONNECTOR);
        stringBuilder.append(", STAC_API= ").append(STAC_API);
        stringBuilder.append(", ASSET_METADATA_EXT_KEY= ").append(ASSET_METADATA_EXT_KEY);


        return stringBuilder.toString();
    }
}
