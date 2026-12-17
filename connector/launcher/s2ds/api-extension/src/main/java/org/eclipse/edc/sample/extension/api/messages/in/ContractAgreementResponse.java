package org.eclipse.edc.sample.extension.api.messages.in;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContractAgreementResponse {
    @JsonProperty("@type")
    String _type;
    @JsonProperty("@id")
    String _id;
    String protocol;
    String state;
    String counterPartyId;
    String counterPartyAddress;
    //callback
    String createdAt;
    String contractAgreementId;
    @JsonProperty("@context")
    NegotiateContractResponse.Context _context;
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Context{
        @JsonProperty("@vocab")
        String _vocab;
        String edc;
        String odrl;
    }


    public boolean isFinalized(){
        return  state.equals("FINALIZED");
    }

}
