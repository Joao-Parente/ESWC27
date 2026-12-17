package org.eclipse.edc.sample.extension.event.utils;

import com.kraftek.stac.core.model.Item;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.edc.sample.extension.event.utils.WellKnowProperties;

@Data
public class MyItem {

    Item item;
    String assetID;


    public MyItem(Item item, String assetID){
        this.item = item;
        this.assetID = assetID;
    }


    public String getS2DSHref(){
        return
                 WellKnowProperties.PROXY_CONSUMER_CONNECTOR +
                 "/api/download?counterPartyAddress=" +
                 WellKnowProperties.MYCONNECTOR_PROTOCOL +
                 "/protocol&assetID=" +
                 assetID;
    }

}
