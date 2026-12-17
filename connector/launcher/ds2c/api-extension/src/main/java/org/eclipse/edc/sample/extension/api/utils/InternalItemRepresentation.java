package org.eclipse.edc.sample.extension.api.utils;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Properties;

@Data
@AllArgsConstructor
public class InternalItemRepresentation {
    private String id;
    private String href;
    private Properties properties;
    private DSDatatype datatype;


    public String getAssetID(){
        return "asset:" + this.getId();
    }
    public String getPolicyID(){
        return "policy:" + this.getId();
    }
    public String getContractID(){
        return "contract:" + this.getId();
    }

    public DSDatatype getDatatype() {
        return datatype;
    }
}


