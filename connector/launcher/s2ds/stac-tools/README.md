# STAC
### Check the stac spec on the image bellow or it on the [docs](https://stacspec.org/en/tutorials/intro-to-stac/)
<img src="stacspec.png" alt="stacspecs" width="900"/>



## STAC Tools
<img src="stactools.png" alt="stactools" width="650"/>



### STAC Browser
"This is a full-fledged Spatio-Temporal Asset Catalog (STAC) browser for STAC APIs and static STAC catalogs."

- Provides a browser interface for STAC catalogs.

### stac-fastapi-pgstac
"stac-fastapi-pgstac is an HTTP interface built in FastAPI. It validates requests and data sent to a PgSTAC backend, ..."

- A STAC API backed by a postgres database.


## Launch a STAC catalog

Launch the stac-fastapi-pgstac  
```shell
docker compose -f 'stac-fastapi-pgstac/compose.yml' up -d --build 'app'
```

Launch the stac-browser
```shell
docker compose -f 'stac-browser/docker-compose.yml' up -d --build 'stac-browser'
```

Load an example of a collection to the catalog
```shell
docker compose -f 'stac-fastapi-pgstac/compose.yml' up -d --build 'loadjoplin' 
```


Create an ITEM of id=stac-test-asset in the collection=JOPLIN where it as an asset href as the extension of the connector of the dataspace
```shell
curl --location 'http://localhost:8082/collections/joplin/items' \
--header 'Content-Type: application/json' \
--data '{
    "type": "Feature",
    "stac_version": "1.0.0",
    "stac_extensions": [],
    "id": "stac-test-asset",
    "bbox": [
        176.86465735875524,
        -72.9927453068842,
        178.4336680925981,
        -72.0124876694908
    ],
    "geometry": {
        "type": "Polygon",
        "coordinates": [
            [
                [
                    176.90734876525534,
                    -72.9927453068842
                ],
                [
                    176.86465735875524,
                    -72.99146546737437
                ],
                [
                    177.18936642547558,
                    -72.0124876694908
                ],
                [
                    178.4336680925981,
                    -72.04567023611742
                ],
                [
                    177.63304373965198,
                    -72.55414509715332
                ],
                [
                    176.90734876525534,
                    -72.9927453068842
                ]
            ]
        ]
    },
    "properties": {
         "datetime": "2018-10-04T21:05:21Z",
         "fc":"Property=testproto://browser?id=S2B_1CCV_20181004_0_L2A"
    },
    "collection": "joplin",
    "assets": {
        "thumbnail": {
            "title": "Thumbnail",
            "type": "image/png",
            "href": "https://roda.sentinel-hub.com/sentinel-s2-l1c/tiles/1/C/CV/2018/10/24/0/preview.jpg",
            "roles": [
                "thumbnail"
            ]
        },
        "S2DS": {
            "title": "Stac to dataspace",
            "type": "text/plain",
            "description":"Download through a S2DS connector",
            "href": "http://localhost:39191/api/download?counterPartyAddress=http://localhost:19194/protocol&assetID=1",
            "roles": [
                "data"
            ]
        }
        
    },
    "links": []
}'
```

To verify and initiate the download of the asset from the dataspace go to:
```
http://localhost:8080/collections/joplin/items/stac-test-asset
```
inside a browser and in the resource "Stac to dataspace" click to open.


Remove item from the collection
```shell
curl --location --request DELETE 'http://localhost:8082/collections/joplin/items/stac-test-asset'
```"