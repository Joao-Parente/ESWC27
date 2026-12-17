package org.eclipse.edc.sample.extension.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.eclipse.edc.sample.extension.api.messages.in.*;
import org.eclipse.edc.sample.extension.api.messages.out.NegotiateContractRequest;
import org.eclipse.edc.sample.extension.api.messages.out.StartTransferRequest;
import org.eclipse.edc.sample.extension.api.utils.SimpleHTTP;
import org.eclipse.edc.sample.extension.api.utils.TemporaryFile;
import org.eclipse.edc.sample.extension.api.utils.UtilsJson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.edc.sample.extension.api.utils.WellKnowProperties;
import org.eclipse.edc.spi.monitor.Monitor;

import static org.eclipse.edc.sample.extension.api.utils.WellKnowProperties.FC_ADRESS;

public class DataspaceOperations {

    public Monitor monitor;



    public DataspaceOperations(Monitor monitor){
        this.monitor = monitor;
    }

    public List<FetchCatalogResponse> fetchCatalog(){

        String url = FC_ADRESS + "/api/catalog/v1alpha/catalog/query";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);

        List<FetchCatalogResponse> fetchCatalogResponse = new ArrayList<>();

        try {
            simpleHTTP.doPost(null);
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();

            switch (status_code){
                case 200:
                    fetchCatalogResponse = UtilsJson.getObjectMapper().readValue(response, new TypeReference<List<FetchCatalogResponse>>() {});
                    break;

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);


            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
        return fetchCatalogResponse;
    }


    public class ContractNegotiationException extends RuntimeException {
        public ContractNegotiationException(){}
        public ContractNegotiationException(String message) {
            super(message);
        }

        public ContractNegotiationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public NegotiateContractResponse negotiateContract(NegotiateContractRequest negotiateContractRequest) throws ContractNegotiationException{

        String url = WellKnowProperties.MYCONNECTOR + "/management/v3/contractnegotiations";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);

        try {
            simpleHTTP.doPost(negotiateContractRequest.toString());
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();


            switch (status_code){
                case 200:
                    return UtilsJson.getObjectMapper().readValue(response, NegotiateContractResponse.class);

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    monitor.severe("Input to negotiate contract (NegotiateContractRequest): " + UtilsJson.getObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(negotiateContractRequest));
                    throw new ContractNegotiationException();

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
    }



    //contract_negotiation_id comes from negotiateContractResponse.get_id();
    public ContractAgreementResponse getContractAgreement(String contract_negotiation_id) throws ContractNegotiationException{
        String url = WellKnowProperties.MYCONNECTOR + "/management/v3/contractnegotiations/" + contract_negotiation_id;
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);

        try {
            simpleHTTP.doGet();
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();


            switch (status_code){
                case 200:
                    return UtilsJson.getObjectMapper().readValue(response, ContractAgreementResponse.class);

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    monitor.severe("Input to get contractAgreeement id (contract_negotiation_id): " + contract_negotiation_id);
                    throw new ContractNegotiationException("Obtaining contract negotiation ID");

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
    }


    public class TransferException extends RuntimeException {
        public TransferException(){}
        public TransferException(String message) {
            super(message);
        }

        public TransferException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    public StartTransferResponse startTransfer(StartTransferRequest startTransferRequest) throws TransferException{
        String url = WellKnowProperties.MYCONNECTOR + "/management/v3/transferprocesses";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);
        try {
            simpleHTTP.doPost(startTransferRequest.toString());
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();


            switch (status_code){
                case 200:
                    return UtilsJson.getObjectMapper().readValue(response, StartTransferResponse.class);

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    monitor.severe("Input to start transfer (StartTransferRequest): " + UtilsJson.getObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(startTransferRequest));
                    throw new TransferException("Starting transfer");

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }
    }

    // Endpoint Data Reference to downlod
    //  transfer_process_id= startTransferResponse.get_id();
    public EndPointAuthorizationResponse getEDR(String transfer_process_id) throws TransferException{
        String url = WellKnowProperties.MYCONNECTOR + "/management/v3/edrs/"+transfer_process_id+"/dataaddress";
        SimpleHTTP simpleHTTP = new SimpleHTTP(url, null);
        try {
            simpleHTTP.doGet();
            int status_code = simpleHTTP.getStatusCode();
            String response = simpleHTTP.getResponseAsString();


            switch (status_code){
                case 200:
                    return UtilsJson.getObjectMapper().readValue(response, EndPointAuthorizationResponse.class);

                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("|"+method+"| Response: " + response);
                    monitor.severe("Input to get EDR (transfer_process_id): " +transfer_process_id);
                    throw new TransferException("Obtaining Endpoint Data Reference");

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }

    }

    public TemporaryFile downloadTo(EndPointAuthorizationResponse endPointAuthorizationResponse, String queryBody){
        String url = endPointAuthorizationResponse.getEndpoint();
        String authorization = endPointAuthorizationResponse.getAuthorization();

        SimpleHTTP simpleHTTP = new SimpleHTTP(url, authorization);

        try {

            // TODO to test is easier with get (e.g json-server)
            //simpleHTTP.doPost(queryBody);
            simpleHTTP.doGet();
            monitor.info("Donwloading currently only alows GETs");
            int status_code = simpleHTTP.getStatusCode();

            switch (status_code){
                case 200:
                    return simpleHTTP.saveResponseToFile();


                default:
                    String method = Thread.currentThread().getStackTrace()[1].getMethodName();
                    monitor.severe("|"+method+"| Status code: " + status_code);
                    monitor.severe("Input to download (EndPointAuthorizationResponse): " + UtilsJson.getObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValueAsString(endPointAuthorizationResponse));
                    throw new TransferException("Trasfering data to temporary file");

            }

        } catch (IOException e) {
            monitor.severe(e.toString());
            throw new RuntimeException(e);
        }



    }



}
