package org.eclipse.edc.sample.extension.api.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UtilS3Transfer {

    public String objectName;
    public String bucketName;



    public UtilS3Transfer(String s3uri){
        String input = s3uri;
        String regex = "s3:\\/\\/[^\\/]+\\/";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);


        if (matcher.find()) {
            String match = matcher.group();  // s3://eodata/
            String href = input.replace(match,"");



            String bucketname = match.replace("s3://","").replace("/","");

            this.objectName = href;
            this.bucketName= bucketname;

        }
        else {
            System.out.println("No match found.");
            System.out.println("Detected s3 but couldnt split s3 string");
            throw new RuntimeException();
        }
    }

    @Override
    public String toString() {
        return "UtilS3Transfer{" +
                "\n  objectName='" + objectName + '\'' +
                "\n, bucketName='" + bucketName + '\'' +
                "\n}";
    }
}
