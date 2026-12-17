package org.eclipse.edc.sample.extension.api.messages.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.StringWriter;

@Data
@AllArgsConstructor
public class StartTransferRequest {
    String connectorID;
    String counterPartyAddress;
    String contract_agrement_id;
    String protocol;
    String transferType;


    @JsonIgnore
    public final String TEMPLATE_VM_CONSENT ="/start-transfer.vm";

    @JsonIgnore
    public String getTEMPLATE_VM_CONSENT(){
        return TEMPLATE_VM_CONSENT;
    }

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
