package org.eclipse.edc.sample.extension.api.messages.in;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.eclipse.edc.sample.extension.api.messages.out.NegotiateContractRequest;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;


@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FetchCatalogResponse {

    @JsonProperty("@id")
    private String _id;
    @JsonProperty("@type")
    private String _type;

    @JsonProperty("dcat:dataset")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<Dcatdataset> dcat_dataset;

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Dcatdataset{
        @JsonProperty("@id")
        private String _id;
        @JsonProperty("@type")
        private String _type;
        @JsonProperty("odrl:hasPolicy")
        private OdrlhasPolicy odrl_hasPolicy;

        @NoArgsConstructor
        @AllArgsConstructor
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class OdrlhasPolicy{
            @JsonProperty("@id")
            private String _id;
            @JsonProperty("@type")
            private String _type;


            @JsonProperty("odrl:permission")
            @JsonDeserialize(using = ToStringDeserializer.class)
            private String odrlPermission;

            @JsonProperty("odrl:prohibition")
            @JsonDeserialize(using = ToStringDeserializer.class)
            private String odrlProhibition;

            @JsonProperty("odrl:obligation")
            @JsonDeserialize(using = ToStringDeserializer.class)
            private String odrlObligation;
        }

        @JsonProperty("dcat:distribution")
        private List<Dcatdistribution> dcat_distribution;

        @NoArgsConstructor
        @AllArgsConstructor
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Dcatdistribution{
            @JsonProperty("@type")
            private String _type;

            @JsonProperty("dct:format")
            private Dctformat dct_format;

            @NoArgsConstructor
            @AllArgsConstructor
            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Dctformat{
                @JsonProperty("@id")
                private String _id;
            }

            @JsonProperty("dcat:accessService")
            private DcataccessService dcat_accessService;
            @NoArgsConstructor
            @AllArgsConstructor
            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class DcataccessService{
                @JsonProperty("@id")
                private String _id;
                @JsonProperty("@type")
                private String _type;
            }


        }
        private String name;
        private String id;

    }
    @JsonProperty("dcat:service")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<Dcatservice> dcat_service;  // for some reason dcat service in some scenarions come as an array of duplicated object....

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Dcatservice{
        @JsonProperty("@id")
        private String _id;
        @JsonProperty("@type")
        private String _type;

        @JsonProperty("dcat:endpointDescription")
        private String dcat_endpointDescription;
        @JsonProperty("dcat:endpointUrl")
        private String dcat_endpointUrl;
        @JsonProperty("dcat:endpointURL")
        private String dcat_endpointURL;

    }
    @JsonProperty("dspace:participantId")
    private String dspace_participantId;



    public static class ToStringDeserializer extends JsonDeserializer<String> {
        @Override
        public String deserialize(JsonParser p, DeserializationContext ctxt)
                throws IOException, JsonProcessingException {
            JsonNode node = p.readValueAsTree();
            return node.toString();
        }
    }

    public NegotiateContractRequest getNegotiateContractFromAssetId(String assetId) throws NoSuchElementException {
        List<Dcatdataset> result = this.dcat_dataset.stream().filter( x -> x._id.equals(assetId)).collect(Collectors.toList());
        if (result.size() == 0) throw new NoSuchElementException("Could not find offerId in Offers of catalog "+this._id);
        if (result.size() > 1 )
            System.out.println("Warn: Returin first matching OfferID. Multiple offers with same offerID in catalog: " + this._id);

        Dcatdataset res = result.get(0);

        String counterPartyAddress = this.dcat_service.get(0).dcat_endpointUrl;
        String protocol = "dataspace-protocol-http";
        String offerId = res.odrl_hasPolicy._id;
        String connectorID = dspace_participantId;
        String target = res._id;
        String permission = res.odrl_hasPolicy.odrlPermission;
        String prohibition = res.odrl_hasPolicy.odrlProhibition;
        String obligation = res.odrl_hasPolicy.odrlObligation;

        return new NegotiateContractRequest(counterPartyAddress, protocol, offerId, connectorID, target, permission, prohibition, obligation,
                res.dcat_distribution);
    }

    public String getCounterPartyAddress(){
        return this.dcat_service.get(0).dcat_endpointUrl;
    }
    public String getConnectorID(){
        return this.dspace_participantId;
    }

}
