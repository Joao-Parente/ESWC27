package org.eclipse.edc.sample.extension.api.utils;

import jakarta.ws.rs.NotFoundException;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;

import java.io.IOException;

public class SimpleHTTP {

    private String url;
    private String authorization;
    private CloseableHttpResponse closeableHttpResponse;



    public SimpleHTTP(String url, String authorization){
        this.url = url;
        this.authorization = authorization;
    }

    public void doLogin(String username, String password) throws IOException{
        closeableHttpResponse = HTTPrequests.login(this.url,username,password);
    }

    public void doGet() throws IOException {
        closeableHttpResponse = HTTPrequests.requestGET(this.url, this.authorization);
    }

    public void doPost(String body) throws  IOException{
        closeableHttpResponse = HTTPrequests.requestPOST(this.url, body, this.authorization);
    }

    public int getStatusCode(){
        if (closeableHttpResponse==null)
            throw new NotFoundException("First do an request");
        return HTTPrequests.getstatusCode(this.closeableHttpResponse);
    }

    public String getResponseAsString() throws IOException {
        if (closeableHttpResponse==null)
            throw new NotFoundException("First do an request");
        return HTTPrequests.getBody(this.closeableHttpResponse);
    }

    public void saveResponseToFile(String filePath) throws IOException {
        if (closeableHttpResponse==null)
            throw new NotFoundException("First do an request");
        HTTPrequests.saveToFile(this.closeableHttpResponse, filePath);
    }




}
