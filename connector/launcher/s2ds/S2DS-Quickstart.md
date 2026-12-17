## Description

- Information to run 1 consumer with S2DS, 1 provider with A2I and 1 federated catalog.
<p float="left">
  <img src="../../../imgs/a2i.png" width="400" /> 
  <img src="../../../imgs/s2ds.png" width="400" /> 
</p>

---

##  Flow
### A2I
A2I is an extension for EDC connectors that monitors asset creation events. When an event occurs, it retrieves the "S2DS" key from the asset properties, which contains a STAC Item. A2I then adds a STAC asset that includes the href of the S2DS extension and incorporates the STAC Item into the data space STAC catalog. The href points to the S2DS extension on the data consumer connector and specifies the provider address and asset ID.
### S2DS
S2DS is an extension for EDC connectors that exposes an API allowing the download of assets from the data space, provided there are no policies restricting access to this connector.
In the example, only the blank connector named MG is running the S2DS extension.

This extension exposes the route 'GET /api/download?counterPartyAddress=...&assetID=...' which, when called, retrieves the asset metadata from the federated catalog, negotiates the asset with the asset provider, transfers the asset to a local folder, and responds with the same file.


## Execution 


### Components
- 1 STAC API catalog
- 1 connector with A2I (Green connector, Provider, SAT)
- 1 connector with S2DS (Blank connector, Consumer, MG)
- 1 Federated-catalog



### STAC API catalog


#### Launch the STAC API catalog (stac-fastapi-pgstac)
```shell
cd  stac-tools
docker compose -f 'stac-fastapi-pgstac/compose.yml' up -d --build 'app'
```

#### Launch the stac-browser
```shell
cd  stac-tools
docker compose -f 'stac-browser/docker-compose.yml' up -d --build 'stac-browser'
```


### Green connector, Provider, SAT
#### Launch Connector
Compile
```sh 
cd ../..
 ./gradlew build 
```
Launch
```sh 
cd ../..
java \
    -Dedc.fs.config=launcher-configs/S2DS/SAT-configuration.properties \
    -jar \
     launcher/s2ds/base/build/libs/connector.jar
```

#### Populate with data
```shell
cd test-data
export SAT_CONNECTOR_ADRESS=http://localhost:19193
./fill1C-test-FPolicies-example.sh 1 $SAT_CONNECTOR_ADRESS a2i
```
#### Launch a HTTP API to server the created asset
```shell
cd test-data
json-server asset-for-json-server.json -p 4000
```


### Blank connector, Consumer, MG
#### Launch Connector
```sh
cd ../..
java \
    -Dedc.fs.config=launcher-configs/S2DS/MG-configuration.properties \
    -jar \
    launcher/s2ds/base/build/libs/connector.jar
```


### Federated Catalog/Broker
A federated catalog that collects offers from each connector every x seconds.
#### Launch Connector
```sh
cd ../..
java \
    -Dparticipants.file=launcher-configs/FederatedCatalog/participants.json \
    -Dedc.fs.config=launcher/federated-catalog/fc-02-standalone/standalone-fc/config.properties \
    -jar \
        launcher/federated-catalog/fc-03-static-node-directory/standalone-fc-with-node-resolver/build/libs/standalone-fc-with-node-resolver.jar
```



### Initiate the Negotiation + Transfer
Wait a few seconds (~3s) for the catalog to hold the retrieve the asset metadata.
#### Manual 
- Call extension S2DS by doing a request to the consumer connector, by providing the provider address and asset id.
```shell
curl  --location \
'http://localhost:39191/api/download?counterPartyAddress=http://localhost:19194/protocol&assetID=1'
```

#### User approach
Open in a browser the stac-browser by going to the url:
```
localhost:8080
```
Navigate the catalog find a STAC item and press open on the S2DS asset inside the Item.




---
[Back](../../../README.md) 