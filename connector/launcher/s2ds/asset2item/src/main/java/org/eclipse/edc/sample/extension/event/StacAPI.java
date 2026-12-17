package org.eclipse.edc.sample.extension.event;

import com.fasterxml.jackson.core.JsonProcessingException;

import javax.naming.NameAlreadyBoundException;
import java.util.List;

public interface StacAPI {


     public void addItem(String stac_item) throws NameAlreadyBoundException, JsonProcessingException;
}
