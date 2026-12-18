# Device Manager API
The device manager API allows managing details of devices. This API is capable of persisting, updating, fetching and deleting device details. 
The API is built using:
 - Java 21 
 - Spring Boot 3.5
 - Maven 3.9.9
 - PostgreSQL

## Table of Contents
- [Project Structure](#project-structure)
- [Domain Rules](#domain-rules)
- [Endpoints](#endpoints)
- [Repository and Docker Configuration](#repository-and-docker-configuration)
- [Sample Requests (Docker)](#sample-requests-docker)
- [Design Decisions](#design-decisions)
- [Tests](#tests)
- [Documentation](#documentation)
- [Limitations and Future Enhancements](#limitations-and-future-enhancements)

## Project Structure
Refer to the project structure below for understanding all the packages.
```
src/main/java/com/devicemanager
├── controller   REST endpoints
├── service      Contains service interface and its implementation
├── repository   JPA repository
├── domain       Device entity as per the shared structure
├── types        DeviceState is an enum which has possible values for a state (Possible values AVAILABLE, IN_USE, INACTIVE)
├── dto          request and response records
├── exception    exception handlers
└── config       Config file for documentation
```
## Domain Rules
1. **Creation Time**: The creation time shall not be updated once the device is created. Operations such as PUT or PATCH shall not update the creation time.
2. **Update Restriction**: The name and brand of a device in IN_USE state can not be changed. The state can still be changed in order to release the device.
3. **Delete Restriction**: A device with IN_USE status shall not be allowed to be deleted.

## Endpoints
**Base Path** : /api/v1/devices
- **Create Device Method: POST Path: /api/v1/devices**
    - This API needs a JSON request and we need to send Name, Brand and State. 
    - The state is optional here and will be set to AVAILABLE if not set.
    - It will return 201 for success and 400 for errors.
  
- **Fetch All Devices Method: GET Path: /api/v1/devices**
    - Fetch all API provides all devices saved in the database.
    - No JSON body is required for this API.
    - API will return 200 on success.
  
- **Fetch Device Using ID Method: GET Path: /api/v1/devices/{id}**
    - Pass the id in the path.
    - The API will return the details of the searched device.
    - Success will return 200 and error will return 400.
  
- **Fetch Device by Brand Method: GET Path: /api/v1/devices/brand/{brand}**
    - Fetch device by brand API will return results where brand matches in the database.
    - The brand shall be passed in the path.
    - 200 will be returned on success and 400 for errors.
  
- **Fetch Device by State Method: GET Path: /api/v1/devices/state/{state}**
    - Fetch device by state API will return results where state matches in the database.
    - The state shall be passed in the path.
    - 200 will be returned on success and 400 for errors.
  
- **Update a Device Method: PUT Path: /api/v1/devices/{id}**
    - API updates name, brand and state of the device.
    - The id shall be passed in the path.
    - JSON body shall contain the updated name, brand and state values.
    - The name and brand of a device in IN_USE state can not be changed. The state can still be changed in order to release the device.
  
- **Update a Device Partially Method: PATCH Path: /api/v1/devices/{id}**
    - API updates the device partially.
    - The id shall be passed in the path.
    - JSON body shall contain the attributes to be updated.
    - The name and brand of a device in IN_USE state can not be changed. The state can still be changed in order to release the device.
  
- **Delete a Device Method: DELETE Path: /api/v1/devices/{id}**
    - API deletes a device based on the id passed in the path.
    - Device can only be deleted if state is not IN_USE.
    - 409 status will be returned if client tries deleting IN_USE device.

## Repository and Docker Configuration
The below repository shall be cloned:
```
git clone https://github.com/rohitsharmatechlead/device-manager-api.git 
```
Once the repository is cloned, we need to make sure we have Docker. Run below commands in terminal:
```
cd device-manager-api
docker compose up --build
```
The first run will download the images and dependencies and it can take a little time. The API once ready will be available at http://localhost:8080. The port information can be seen in docker-compose.yml. Once Docker is up it will start two containers i.e. PostgreSQL 16 and app. The application image is also configured to start in two stages i.e. compilation of the jar with the Maven and then followed by it run on a Java 21 JRE. 

Use below command to stop the application:
```
docker compose down
```
## Sample Requests (Docker)

Create a Device
```
curl -X POST localhost:8080/api/v1/devices -H 'Content-Type: application/json' \
  -d '{"name":"Pixel 8","brand":"Google"}'
```
Fetch all Devices
```
curl localhost:8080/api/v1/devices
```
Fetch device by Id
```
curl localhost:8080/api/v1/devices/1
```
Fetch device by brand
```
curl localhost:8080/api/v1/devices/brand/google
```
Fetch device by state
```
curl localhost:8080/api/v1/devices/state/available
```
Update Device
```
curl -X PUT localhost:8080/api/v1/devices/1 -H 'Content-Type: application/json' \
  -d '{"name":"Pixel 9","brand":"Google","state":"INACTIVE"}'
```
Partially Update a Device
```
curl -X PATCH localhost:8080/api/v1/devices/1 -H 'Content-Type: application/json' \
  -d '{"state":"IN_USE"}'
``` 
Delete a Device
```
curl -X DELETE localhost:8080/api/v1/devices/1
```
## Design Decisions
- The controller, service, repository and entity have only one job. Also service is a interface with its implementation.
- To stop users for setting fields that can not be changed, separate request types has been created under dto folder for create/put and patch APIs.
- The rules to not allow update/delete for IN_USE devices has been enforced by update and validateState methods respectively has been added in the Domain entity.
- Unknown JSON properties are rejected and exception is thrown with 400.
- The service loads the entity before updating it, and on updates to entity JPA dirty checking feature updates the record.
- The service is kept read-only by default and @Transactional is used for write methods which overrides the service level read-only Transactional behaviour.
- Exception handlers are created to handle exceptions using @RestControllerAdvice.
- Status codes follow the REST conventions.
- PostgreSQL is used for the data persistence.

## Tests
The API has 24 tests implemented and these are mocked so no database or docker is required.
```
src/test/java/com/devicemanager
├── DeviceTest                 It covers domain rules of the entity
├── DeviceServiceImplTest      It covers the service logic using a mocked repository
├── DeviceControllerTest       It covers service contracts with a mocked service
```
## Documentation
The API documentation can be accessed while application is running:
Swagger UI
```
http://localhost:8080/swagger-ui.html
```
JSON Specification
```
http://localhost:8080/v3/api-docs
```
## Limitations and Future Enhancements
- **No Locking Mechanism**: Optimistic locking approach can be implemented in order to prevent concurrent updates from overwriting each other.
- **Pagination**: Pagination can be implemented, as data grows fetching by brand, state or all devices can yield a big result set.
- **Test Cases**: Test cases are mocked as of now and can be updated to test against real database.
- **Database Indexes**: Index on brand or state can be created to speed up fetch queries.
- **Operational Upgrades**: A health endpoint, request correlation id can be implemented.
- **Sequential Id**: A sequential device id is easy to guess, so it can be upgraded to a UUID.



        
