package org.eclipse.edc.sample.extension.api.utils;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UtilToCopernicusResponse {

    private List<InternalItemRepresentation> iir_list;
    private int ignored;

    private List<String> collections_error;
    private List<String> collections_ok;


}
