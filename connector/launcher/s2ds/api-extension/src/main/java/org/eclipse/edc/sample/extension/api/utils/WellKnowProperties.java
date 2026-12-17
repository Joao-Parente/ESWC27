package org.eclipse.edc.sample.extension.api.utils;

public class WellKnowProperties {
    public static String MYCONNECTOR;// ="http://localhost:39193";

    public static String FC_ADRESS;// = "http://localhost:39196";

    public static String TEMP_DIR;// = "temp/";

    public static int NUMBER_TRIES_CONTRACT_AGREEMENT =3;
    public static int DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT= 2000; //miliseconds

    public static int NUMBER_TRIES_EDR =3;
    public static int DELAY_BETWEEN_TRIES_EDR= 2000; //miliseconds


    public static String getProperties(){

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("WellKnowProperties:   ");
        stringBuilder.append(", MYCONNECTOR= ").append(MYCONNECTOR);
        stringBuilder.append(", FC_ADRESS= ").append(FC_ADRESS);
        stringBuilder.append(", TEMP_DIR= ").append(TEMP_DIR);
        stringBuilder.append(", NUMBER_TRIES_CONTRACT_AGREEMENT= ").append(NUMBER_TRIES_CONTRACT_AGREEMENT);
        stringBuilder.append(", DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT= ").append(DELAY_BETWEEN_TRIES_CONTRACT_AGREEMENT);
        stringBuilder.append(", NUMBER_TRIES_EDR= ").append(NUMBER_TRIES_EDR);
        stringBuilder.append(", DELAY_BETWEEN_TRIES_EDR= ").append(DELAY_BETWEEN_TRIES_EDR);

        return stringBuilder.toString();
    }
}
