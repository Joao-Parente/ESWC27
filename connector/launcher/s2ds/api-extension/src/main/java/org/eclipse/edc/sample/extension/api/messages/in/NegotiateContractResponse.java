package org.eclipse.edc.sample.extension.api.messages.in;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.StringWriter;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NegotiateContractResponse {

    @JsonProperty("@type")
    String _type;
    @JsonProperty("@id")
    String _id;
    String createdAt;
    @JsonProperty("@context")
    Context _context;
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
}


/*
{
  "@type" : "IdResponse",
  "@id" : "da70a6c4-3098-4159-bd3d-bdb59cf057fb",
  "createdAt" : 1762442657732,
  "@context" : {
    "@vocab" : "https://w3id.org/edc/v0.0.1/ns/",
    "edc" : "https://w3id.org/edc/v0.0.1/ns/",
    "odrl" : "http://www.w3.org/ns/odrl/2/"
  }
}
 */

