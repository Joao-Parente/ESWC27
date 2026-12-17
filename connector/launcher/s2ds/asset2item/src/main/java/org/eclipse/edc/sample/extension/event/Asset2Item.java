package org.eclipse.edc.sample.extension.event;


import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface Asset2Item {

    /**
     *
     * @param properties Metadata inside the dataspace asset property DS2C
     * @param assetID  data space assetID
     * @return
     */
    public String convert(String properties, String assetID) throws IOException;



}
