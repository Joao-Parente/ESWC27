/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to you under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.eclipse.edc.sample.extension.api.utils;

import com.google.common.base.Charsets;
import com.google.common.io.CharStreams;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.util.NoSuchElementException;
import java.util.UUID;

public class HTTPrequests {


    public static CloseableHttpResponse requestPOST(String url, @Nullable String body_str, String authorization) throws IOException {

        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        httpPost.addHeader("Content-type","application/json");
        if (authorization!=null) httpPost.addHeader("Authorization",authorization);

        if (body_str!=null){
            HttpEntity body = new StringEntity(body_str);
            httpPost.setEntity(body);
        }


        return httpclient.execute(httpPost);
    }

    public static CloseableHttpResponse requestGET(String url, String authorization) throws IOException {

        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(url);
        //httpGet.addHeader("Content-type","application/json");
        if (authorization!=null) httpGet.addHeader("Authorization",authorization);




        return httpclient.execute(httpGet);
    }

    public static int getstatusCode(CloseableHttpResponse x) {
        return x.getStatusLine().getStatusCode();
    }
    public static String getBody(CloseableHttpResponse x) throws IOException {
        return CharStreams.toString(
                new InputStreamReader(
                        x.getEntity().getContent(), Charsets.UTF_8));
    }

    //Returns filepath as String
    public static TemporaryFile saveToFile(CloseableHttpResponse x) throws IOException {
        String filePath = null;
        String contentType = null;
        try{
            filePath = extractFilename(x);
        }catch (NoSuchElementException e){
            String uuid = String.valueOf(UUID.randomUUID());
            filePath = WellKnowProperties.TEMP_DIR + uuid;
        }
        try{
            contentType = extractContentType(x);
        }
        catch (NoSuchElementException e){
            e.printStackTrace();
        }

        BufferedInputStream bis = new BufferedInputStream(x.getEntity().getContent());
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
        int inByte;
        while((inByte = bis.read()) != -1) bos.write(inByte);
        bis.close();
        bos.close();

        return new TemporaryFile(filePath,contentType);
    }



    private static String extractFilename(CloseableHttpResponse response) throws NoSuchElementException {
        Header header = response.getFirstHeader("Content-Disposition");
        if (header == null) {
            throw new NoSuchElementException("Header has no filename #1");
        }
        String value = header.getValue(); // e.g. attachment; filename="myfile.zip"

        for (String part : value.split(";")) {
            part = part.trim();
            if (part.startsWith("filename=")) {
                return part.substring(part.indexOf('=') + 1).replace("\"", "");
            }
        }

        throw new NoSuchElementException("Header has no filename #2");
    }
    private static String extractContentType(CloseableHttpResponse response) throws NoSuchElementException {
        Header header = response.getFirstHeader("Content-Type");
        if (header == null) {
            throw new NoSuchElementException("Header has no content-type #1");
        }
        return header.getValue();
    }





    public static void close(CloseableHttpResponse x) throws IOException {
        x.close();
    }
}
