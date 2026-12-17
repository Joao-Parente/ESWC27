package org.eclipse.edc.sample.extension.api.messages.out;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;
import org.eclipse.edc.sample.extension.api.messages.in.FetchCatalogResponse;

import java.io.StringWriter;
import java.util.List;

@Data
@AllArgsConstructor
public class NegotiateContractRequest {

    String counterPartyAddress;
    String protocol;
    String offerId;
    String connectorID;
    String target;
    String permission;
    String prohibition;
    String obligation;


    List<FetchCatalogResponse.Dcatdataset.Dcatdistribution> dcat_distribution;

    public final String TEMPLATE_VM_CONSENT ="/negotiate-contract.vm";


    public String toString(){
        VelocityEngine velocityEngine = new VelocityEngine();
        velocityEngine.setProperty(RuntimeConstants.RESOURCE_LOADERS, "classpath");
        velocityEngine.setProperty("resource.loader.classpath.class", ClasspathResourceLoader.class.getName());
        velocityEngine.init();

        //Load Template
        Template t = velocityEngine.getTemplate(TEMPLATE_VM_CONSENT);

        //Load Context
        VelocityContext context = new VelocityContext();
        context.put("c",this);

        //Prepare Output
        StringWriter writer = new StringWriter();
        t.merge(context, writer);

        //Return
        return writer.toString();
    }
}
