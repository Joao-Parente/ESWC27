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
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class HTTPrequests {


    public static CloseableHttpResponse login(String url,String username,String password) throws IOException {

        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        httpPost.addHeader("Content-type","application/x-www-form-urlencoded");
        httpPost.addHeader("Cookie","SERVERID=keycloak001.waw2");

        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("grant_type", "password"));
        params.add(new BasicNameValuePair("client_id", "cdse-public"));
        params.add(new BasicNameValuePair("client_secret", "my-secret"));
        params.add(new BasicNameValuePair("username",username));
        params.add(new BasicNameValuePair("password",password));
        httpPost.setEntity(new UrlEncodedFormEntity(params));

        return httpclient.execute(httpPost);

    }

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

    public static void saveToFile(CloseableHttpResponse x, String filePath) throws IOException {
        BufferedInputStream bis = new BufferedInputStream(x.getEntity().getContent());
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
        int inByte;
        while((inByte = bis.read()) != -1) bos.write(inByte);
        bis.close();
        bos.close();
    }

    public static void close(CloseableHttpResponse x) throws IOException {
        x.close();
    }
}
