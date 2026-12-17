package org.eclipse.edc.sample.extension.api.utils;

import java.util.List;

public class WellKnowProperties {
    public static  int LIMIT_PERCOLLECTION = 66;
    public static  int LIMIT_PERITEM = 6;


    public static String MYCONNECTOR;// ="http://localhost:39193";

    public static String MYCONNECTOR_HTTP; //http://localhost:19193"

    public static String MYCONNECTOR_ID; // SAT
    public static String MYCONNECTOR_PROTOCOL;  //http://localhost:19194/protocol"


    public static String STAC_CATALOG; //https://stac.dataspace.copernicus.eu/v1/

    public static String S3_URI;

    public static String POLICY_ID = "POLICY_ID";
    public static String CONTRACT_ID = "CONTRACT_ID";

    public static String PROPERTY_TAG = "DS2C";

    public static String PARTICIPANT_ID; // =SAT

    public static int LIMIT_COPERNICUS = 10000;

    public static String COPERNICUS_USERNAME_TOKEN = "";
    public static String COPERNICUS_PASSWORD_TOKEN = "";




    public static String getProperties() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("WellKnowProperties:   ");
        stringBuilder.append(" MYCONNECTOR= ").append(MYCONNECTOR);
        stringBuilder.append(" MYCONNECTOR_HTTP= ").append(MYCONNECTOR_HTTP);
        stringBuilder.append(", STAC_CATALOG= ").append(STAC_CATALOG);

        stringBuilder.append(", POLICY_ID= ").append(POLICY_ID);
        stringBuilder.append(", CONTRACT_ID= ").append(CONTRACT_ID);

        stringBuilder.append(", LIMIT_COPERNICUS= ").append(LIMIT_COPERNICUS);

        stringBuilder.append(", COPERNICUS_USERNAME_TOKEN= ").append(COPERNICUS_USERNAME_TOKEN);


        return stringBuilder.toString();
    }

}
