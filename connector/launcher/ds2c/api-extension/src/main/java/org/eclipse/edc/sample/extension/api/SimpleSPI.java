package org.eclipse.edc.sample.extension.api;

import lombok.SneakyThrows;
import org.eclipse.edc.connector.controlplane.asset.spi.domain.Asset;
import org.eclipse.edc.connector.controlplane.contract.spi.types.offer.ContractDefinition;
import org.eclipse.edc.connector.controlplane.policy.spi.PolicyDefinition;
import org.eclipse.edc.connector.controlplane.services.spi.asset.AssetService;
import org.eclipse.edc.connector.controlplane.services.spi.contractdefinition.ContractDefinitionService;
import org.eclipse.edc.connector.controlplane.services.spi.policydefinition.PolicyDefinitionService;
import org.eclipse.edc.dataaddress.httpdata.spi.HttpDataAddressSchema;
import org.eclipse.edc.policy.model.Action;
import org.eclipse.edc.policy.model.Permission;
import org.eclipse.edc.policy.model.Policy;
import org.eclipse.edc.sample.extension.api.utils.*;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.query.Criterion;
import org.eclipse.edc.spi.result.ServiceResult;
import org.eclipse.edc.spi.types.domain.DataAddress;

import static org.eclipse.edc.spi.constants.CoreConstants.EDC_NAMESPACE;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import static org.eclipse.edc.sample.extension.api.CopernicusToDS.getObjectMapper;

public class SimpleSPI {



    private Monitor monitor;
    private AssetService assetService;
    private PolicyDefinitionService policyDefinitionService;
    private ContractDefinitionService contractDefinitionService;


    public  SimpleSPI(Monitor monitor,AssetService assetService, PolicyDefinitionService policyDefinitionService, ContractDefinitionService contractDefinitionService){
        this.monitor = monitor;
        this.assetService = assetService;
        this.policyDefinitionService = policyDefinitionService;
        this.contractDefinitionService = contractDefinitionService;

    }

    public void init(){
        initPolicyDefinition();
        initContractDefiniton();
    }

    public void initContractDefiniton(){

        String policyID = WellKnowProperties.POLICY_ID;
        String contractID = WellKnowProperties.CONTRACT_ID;


        Criterion criterion = Criterion.Builder.newInstance()
                .operandLeft(WellKnowProperties.PROPERTY_TAG)
                .operator("=")
                .operandRight(Boolean.TRUE)
                .build();


        ContractDefinition definition = ContractDefinition.Builder.newInstance()
                //.participantContextId(WellKnowProperties.PARTICIPANT_ID)
                .id(contractID)
                .accessPolicyId(policyID)
                .contractPolicyId(policyID)
                .assetsSelectorCriterion(criterion)
                .build();


        ServiceResult<ContractDefinition> resultcontract = contractDefinitionService.create(definition);
        if (resultcontract.succeeded()) {
            monitor.info("✅ Contract definition created: " + definition.getId());
        } else {
            monitor.severe("❌ Failed to create contract definition: " + resultcontract.getFailureMessages());
        }


    }
    public void initPolicyDefinition(){
        String policyID = WellKnowProperties.POLICY_ID;


        Permission permission = Permission.Builder.newInstance()
                .action(Action.Builder.newInstance().type("use").build())
                .build();

        Policy policy = Policy.Builder.newInstance()
                //.permission(permission)
                .build();

        PolicyDefinition policyDefinition = PolicyDefinition.Builder.newInstance()
                //.participantContextId(WellKnowProperties.PARTICIPANT_ID)
                .id(policyID)
                .policy(policy)
                .build();

        ServiceResult<PolicyDefinition> resultpolicy = policyDefinitionService.create(policyDefinition);
        if (resultpolicy.succeeded()) {
            monitor.info("✅ Policy created: " + policyDefinition.getId());
        } else {
            monitor.severe("❌ Policy creation failed: " + resultpolicy.getFailureMessages());
        }
    }


    /* SPI */
    public void createAll(InternalItemRepresentation iir){
        createAsset(iir);
    }
    @SneakyThrows
    public void createAsset(InternalItemRepresentation iir){

        String assetID = iir.getAssetID();
        String endpoint= iir.getHref();


        monitor.debug("CreateAsset: InternalItemRepresentation:\n" +getObjectMapper().writeValueAsString(iir));
        DataAddress dataAddress;

        if (iir.getDatatype()== DSDatatype.R_HTTP){
            iir.getProperties().setProperty("data:valid",LocalDateTime.now().plusMinutes(5).toString());
            iir.getProperties().setProperty( EDC_NAMESPACE+"id",assetID);
            String href= (String) iir.getProperties().get("data:href");

            String token = CopernicusToDS.getToken();

            dataAddress = DataAddress.Builder.newInstance()
                    .type("HttpData")
                    .property(HttpDataAddressSchema.BASE_URL, href)
                    .property("proxyQueryParams","true")
                    .property("proxyMethod","true")
                    .property("proxyBody","true")
                    .property("proxyPath","true")
                    .property("authKey","Authorization")
                    .property("authCode","Bearer "+token)
                    .build();

        }
        else if (iir.getDatatype()== DSDatatype.HTTP){
            dataAddress = DataAddress.Builder.newInstance()
                    .type("HttpData")
                    .property(HttpDataAddressSchema.BASE_URL, WellKnowProperties.MYCONNECTOR_HTTP + "/api/assetGen?assetId=" + iir.getAssetID())
                    .property("proxyQueryParams","true")
                    .property("proxyMethod","true")
                    .property("proxyBody","true")
                    .property("proxyPath","true")
                    .build();
        }
        else if (iir.getDatatype()== DSDatatype.S3){
            UtilS3Transfer utilS3Transfer = new UtilS3Transfer(iir.getHref());
            dataAddress = DataAddress.Builder.newInstance()
                        .type("AmazonS3")
                        .property(EDC_NAMESPACE+"region","eu-central-1")
                        .property(EDC_NAMESPACE+"bucketName", utilS3Transfer.bucketName)
                        .property(EDC_NAMESPACE+"objectName", utilS3Transfer.objectName)
                        .property(EDC_NAMESPACE+"endpointOverride", WellKnowProperties.S3_URI)
                        .build();
        }
        else {
            dataAddress = DataAddress.Builder.newInstance()
                    .type("HttpData")
                    .property(HttpDataAddressSchema.BASE_URL, "https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/404")
                    .property("proxyQueryParams","true")
                    .property("proxyMethod","true")
                    .property("proxyBody","true")
                    .property("proxyPath","true")
                    .build();
        }

        Asset.Builder assetBuilder = Asset.Builder.newInstance()
                //.participantContextId(WellKnowProperties.PARTICIPANT_ID)
                .id(assetID)
                .name("My Example Asset")
                .property("DSDatatype",iir.getDatatype().toString())
                .property(WellKnowProperties.PROPERTY_TAG,Boolean.TRUE)
                .dataAddress(dataAddress);

        monitor.debug("Adding properties to asset "+iir.getAssetID());
        Properties properties = iir.getProperties();
        for( String key : properties.stringPropertyNames()){
            assetBuilder.property(key,properties.get(key));
            monitor.debug(key +" = " + properties.get(key));
        }


        Asset asset = assetBuilder.build();

        ServiceResult<Asset> result = assetService.create(asset);
        if (result.succeeded()) {
            monitor.info("✅ Asset created: " + result.getContent().getId());
            monitor.info("✅ Asset Data Adress Properties " + result.getContent().getDataAddress().getProperties());
        } else {
            monitor.severe("❌ Asset creation failed: " + result.getFailureMessages());
            monitor.severe("❌ href ="+ result.getContent().getDataAddress().getStringProperty(HttpDataAddressSchema.BASE_URL));
        }

    }

    /** Depreceated **/
    public void createPolicy(InternalItemRepresentation iir){
        String policyID = iir.getPolicyID();


        Permission permission = Permission.Builder.newInstance()
                .action(Action.Builder.newInstance().type("use").build())
                .build();

        Policy policy = Policy.Builder.newInstance()
                .permission(permission)
                .build();

        PolicyDefinition policyDefinition = PolicyDefinition.Builder.newInstance()
                .id(policyID)
                .policy(policy)
                .build();

        ServiceResult<PolicyDefinition> resultpolicy = policyDefinitionService.create(policyDefinition);
        if (resultpolicy.succeeded()) {
            monitor.info("✅ Policy created: " + policyDefinition.getId());
        } else {
            monitor.severe("❌ Policy creation failed: " + resultpolicy.getFailureMessages());
        }
    }
    /** Depreceated **/
    public void createContract(InternalItemRepresentation iir){

        String assetID = iir.getAssetID();
        String policyID = iir.getPolicyID();
        String contractID = iir.getContractID();

        ContractDefinition old_contractDefinition = contractDefinitionService.findById(contractID);

        if ( old_contractDefinition!=null) updateContract( assetID);

        else {
            Criterion criterion = Criterion.Builder.newInstance()
                    .operandLeft("id") // left-hand side, usually asset property
                    .operator("=")
                    .operandRight(assetID)      // right-hand side value
                    .build();


            ContractDefinition definition = ContractDefinition.Builder.newInstance()
                    .id(contractID)
                    .accessPolicyId(policyID)
                    .contractPolicyId(policyID)
                    .assetsSelectorCriterion(criterion)
                    //
                    // !AssetSelector doesn’t match any asset!
                    //  If your ContractDefinition has a selector like asset:prop:id = "my-asset"
                    //  But your asset doesn’t have a property asset:prop:id = "my-asset", no ContractOffer will be generated.
                    .build();


            ServiceResult<ContractDefinition> resultcontract = contractDefinitionService.create(definition);
            if (resultcontract.succeeded()) {
                monitor.info("✅ Contract definition created: " + definition.getId());
            } else {
                monitor.severe("❌ Failed to create contract definition: " + resultcontract.getFailureMessages());
            }
        }

    }


    public InternalItemRepresentation getAsset(String id){


        Asset asset = assetService.findById(id);

        monitor.debug("Getting Asset " + asset.getId());
        monitor.debug("Properties: " + asset.getProperties());
        String href;
        DSDatatype dsDatatype = DSDatatype.valueOf((String) asset.getProperty("DSDatatype"));

        if (dsDatatype == DSDatatype.R_HTTP){ //DSDatatype.R_HTTP with token already
            href=asset.getDataAddress().getStringProperty("baseUrl");
        }
        else if(dsDatatype == DSDatatype.S3){ //DSDatatype.S3
            href=asset.getDataAddress().getStringProperty("endpointOverride");
        }
        else href="";

        Properties properties = new Properties();
        properties.putAll(asset.getProperties());

        return new InternalItemRepresentation(asset.getId(),href,properties,dsDatatype);

    }



    public boolean deleteAll(String assetId){
        monitor.info("deleteAll asset=" + assetId);

        return deleteAsset(assetId);
                //deleteContract(iir) && deletePolicy(iir) && deleteAsset(iir);
    }

    public boolean hideAsset(String assetID){
        Asset asset =assetService.findById(assetID);

        asset.getProperties().put(WellKnowProperties.PROPERTY_TAG,Boolean.FALSE);

        ServiceResult<Asset>  serviceResult = assetService.update(asset);
        if (serviceResult.succeeded()) {
            monitor.info("✅ Asset hidden: " + serviceResult.getContent());
            return true;
        } else {
            monitor.severe("❌ Asset hidden failed: " + serviceResult.getFailureMessages());
            return false;
        }

    }
    public boolean deleteAsset(String assetId){
        ServiceResult<Asset>  serviceResult =assetService.delete(assetId);
        if (serviceResult.succeeded()) {
            monitor.info("✅ Asset deleted: " + serviceResult.getContent());
            return true;
        } else {
            monitor.severe("❌ Asset delete failed: " + serviceResult.getFailureMessages());
            // Asset is referenced in contract agreement
            hideAsset(assetId);
            return false;
        }
    }


    /** Depreceated as we have only 1 policy 1 contract N assets */
    public boolean deletePolicy(InternalItemRepresentation iir){
        ServiceResult<PolicyDefinition>  serviceResult =policyDefinitionService.deleteById(iir.getPolicyID());
        if (serviceResult.succeeded()) {
            monitor.info("✅ Policy deleted: " + serviceResult.getContent());
            return true;
        } else {
            monitor.severe("❌ Policy delete failed: " + serviceResult.getFailureMessages());
            return false;
        }
    }
    public boolean deleteContract(InternalItemRepresentation iir){
        ServiceResult<ContractDefinition>  serviceResult =contractDefinitionService.delete(iir.getContractID());
        if (serviceResult.succeeded()) {
            monitor.info("✅ Contract deleted: " + serviceResult.getContent());
            return true;
        } else {
            monitor.severe("❌ Contract delete failed: " + serviceResult.getFailureMessages());
            return false;
        }
    }
    /** Depreceated as empty asset selection selects all**/
    public void updateContract(String assetId){

        String contractID = WellKnowProperties.CONTRACT_ID;

        ContractDefinition old_contractDefinition = contractDefinitionService.findById(contractID);

        List<Criterion> criteria  = old_contractDefinition.getAssetsSelector();

        Criterion criterion = Criterion.Builder.newInstance()
                .operandLeft("id") // left-hand side, usually asset property
                .operator("=")
                .operandRight(assetId)      // right-hand side value
                .build();

        criteria.add(criterion);


        ContractDefinition definition = ContractDefinition.Builder.newInstance()
                //.participantContextId(WellKnowProperties.PARTICIPANT_ID) 0.15.1
                .id(old_contractDefinition.getId())
                .accessPolicyId(old_contractDefinition.getAccessPolicyId())
                .contractPolicyId(old_contractDefinition.getContractPolicyId())
                .assetsSelector(criteria)
                .build();


        ServiceResult<Void> resultcontract = contractDefinitionService.update(definition);
        if (resultcontract.succeeded()) {
            monitor.info("✅ Updated Contract definition created: " + definition.getId());
        } else {
            monitor.severe("❌ Failed to update contract definition: " + resultcontract.getFailureMessages());
        }


    }


}
