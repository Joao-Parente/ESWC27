package org.eclipse.edc.sample.extension.api.messages.in;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EndPointAuthorizationResponse {

        private String authorization;
        private String endpoint;
}
