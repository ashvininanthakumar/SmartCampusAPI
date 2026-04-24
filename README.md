# Smart Campus Sensor & Room Management API

## 1. API Overview

The Smart Campus Sensor & Room Management API is a RESTful API built using JAX-RS Jersey 2.35 and deployed on Apache Tomcat.

It manages three main resources:

- **Rooms**
- **Sensors**
- **Sensor Readings**

**Base URL:**
```
http://localhost:8080/SmartCampusAPI/api/v1/
```

**Technology Stack:**

| Technology | Details |
|---|---|
| Language | Java 8 |
| Framework | Jersey 2.35 |
| Server | Apache Tomcat |
| Storage | ConcurrentHashMap (in-memory) |



## 2. How to Build and Run

Follow these steps using Apache NetBeans IDE:

1. Open Apache NetBeans IDE
2. Open the project
3. Right-click the project → **Clean and Build**
4. Right-click the project → **Run**
5. Open browser and visit:

```
http://localhost:8080/SmartCampusAPI/api/v1/
```



## 3. Sample curl Commands

### GET /api/v1 — Discovery

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/
```

### POST /api/v1/rooms

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"LIB-301","name":"Library Quiet Study","capacity":50}'
```

### POST /api/v1/sensors

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":22.5,"roomId":"LIB-301"}'
```

### POST /api/v1/sensors/TEMP-001/readings

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"value":24.7}'
```

### GET /api/v1/sensors?type=Temperature

```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"
```

### GET /api/v1/rooms

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms
```

### DELETE /api/v1/rooms/LIB-301

```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301
```



## 4. Report - Question Answers

### Part 1 - Setup and Discovery

#### Question 1: JAX-RS Resource Lifecycle 

When someone sends a request to the API, JAX-RS creates a fresh copy of the resource class to handle it. After the request is done, that copy is thrown away. This means if any data is saved inside the resource class, it will be lost straight away.

To fix this problem, a separate class called `DataStore` was created. This class holds all the rooms, sensors, and readings in special storage boxes called `ConcurrentHashMap`s. These storage boxes are marked as `static`, which means they stay alive the whole time the server is running and every request can access them.

Normal `HashMap`s were not used because when many requests arrive at the same time, two of them might try to write to the same storage box at the same moment. This can break the data or cause the server to crash. `ConcurrentHashMap` solves this problem by making sure only one request can write to a specific spot at a time, keeping the data safe at all times.



#### Question 2: HATEOAS 

HATEOAS means the API includes links to other parts of itself inside every response. Think of it like a website - when a page loads, it shows a menu with links to other pages. The user does not need to memorise or guess any URLs.

In this API, when someone visits `GET /api/v1`, the response includes links to `/api/v1/rooms` and `/api/v1/sensors`. This means a developer can start at the main URL and find everything else just by following the links in the responses.

This is much better than static documentation because documentation can become outdated quickly when URLs change. With HATEOAS, the API itself tells the client where everything is. This makes the API easier to explore, easier to use, and reduces mistakes caused by wrong or old documentation.



### Part 2 - Room Management

#### Question 3: Returning IDs vs Full Room Objects 

If the API only returns IDs, the response is small and quick. But if the client needs to show the room name, capacity, or sensor list, it has to send another request for every single room. If there are 50 rooms, that means 51 requests in total. This wastes time and creates a lot of extra network traffic.

If the API returns full room objects, the response is a bit bigger but the client gets everything it needs in just one request. For a Smart Campus system where managers need to see room details straight away, returning full objects is the better choice. One slightly bigger response is much better than making 50 extra requests.



#### Question 4: Is DELETE Idempotent? 

DELETE is idempotent in this API. Idempotent means that performing the same operation multiple times will always result in the same final state. In this case, when a DELETE request is sent for the first time, the room is found and successfully removed, returning a `200 OK` response. After that, if the same DELETE request is sent again, the room no longer exists, so the server responds with `404 Not Found`. Any further DELETE requests will continue to return `404 Not Found` because the resource has already been deleted. Even though the response codes may differ between the first and subsequent requests, the important point is that the final state of the server does not change—the room remains deleted. This consistent final outcome is what makes the DELETE operation idempotent.


### Part 3 - Sensor Operations

#### Question 5: @Consumes Mismatch 

The `@Consumes(MediaType.APPLICATION_JSON)` annotation is like a sign on the door that says JSON only. If a client tries to send data in a different format like plain text or XML, JAX-RS reads that sign and blocks the request immediately. The resource method code never even runs.

Instead of running the code, JAX-RS automatically sends back a `415 Unsupported Media Type` error. This tells the client clearly that the format was wrong. This protects the API from receiving data it cannot understand, without needing to write any extra checking code inside the methods.



#### Question 6: @QueryParameter vs Path Parameter 

Using `?type=CO2` at the end of the URL is called a query parameter. Putting the type inside the URL like `/sensors/type/CO2` is called a path parameter. Query parameters are better for filtering for these reasons.

Query parameters are optional. `GET /api/v1/sensors` works without any filter and returns everything. `GET /api/v1/sensors?type=CO2` filters the results. Both use the exact same endpoint. With path parameters, two completely separate endpoints would be needed.

Path parameters are meant to identify a specific resource like a specific room or sensor. A filter is not a resource, it is just a way to narrow down a list. Using a query parameter makes this clear and follows the standard way all major APIs handle filtering and searching.



### Part 4 - Sub-Resources

#### Question 7: Sub-Resource Locator Pattern Benefits 

Instead of putting all the code for rooms, sensors, and readings inside one giant file, the work is split into separate classes. When a request comes in for `/sensors/{id}/readings`, `SensorResource` passes the work to a separate class called `SensorReadingResource` to handle it.

This makes the code much easier to manage. Imagine a book with no chapters - everything in one long block. It would be very hard to find anything. Separate classes are like chapters, each one handling one specific job.

In a large API with many endpoints, one massive file would have thousands of lines. If something breaks in the readings section, the whole file has to be searched. With separate classes, only the `SensorReadingResource` file needs to be checked. This saves time, reduces mistakes, and makes the code much easier to understand for anyone reading it.



### Part 5 - Error Handling and Logging

#### Question 8: Why 422 Instead of 404? 

A `404` error means the URL or page was not found. But when a sensor is created with a `roomId` that does not exist, the URL `/api/v1/sensors` is perfectly fine and working. The problem is not the URL, it is the data inside the request.

A `422 Unprocessable Entity` error means the request arrived fine and the JSON was correct, but the information inside it cannot be processed. In this case, the `roomId` points to a room that does not exist in the system.

Using `422` is more helpful for the developer because it tells them exactly where the problem is - inside the request data, not the URL. A `404` would confuse them into thinking the endpoint itself is broken, which wastes time and makes debugging much harder.



#### Question 9: Security Risks of Exposing Stack Traces 

A Java stack trace is like a detailed map of the inside of the application. If it is shown to outside users, attackers can use it to find weaknesses and attack the system.

A stack trace reveals:

- The names of files and classes  inside the project, showing attackers exactly how the code is structured.
- Which libraries and versions are being used. If one of those library versions has a known security problem, an attacker can look it up and use it to attack the system.
- Exactly which line of code caused the error. This helps attackers figure out which specific input broke the system, so they can keep sending similar inputs to cause more damage.

The `GlobalExceptionMapper` in this API catches all unexpected errors and only sends back a safe simple message saying something went wrong. No internal details are revealed. All the real error details are saved in the server logs where only administrators can see them.



#### Question 10: Filters vs Manual Logging 

If logging was added manually inside every resource method, the same lines of code would have to be written dozens of times across many different files. If the log format ever needed to change, every single method in every file would have to be updated one by one. This takes a long time and makes it easy to miss some methods by accident.

Using a JAX-RS filter means the logging code is written once in one single file called `LoggingFilter`. Because it is marked with `@Provider`, JAX-RS automatically runs it for every single request and response without any extra setup needed.

This is like putting one security camera at the main entrance of a building instead of putting a separate camera inside every room. Everything is captured in one place, nothing gets missed, and if the camera needs to be upgraded, only one camera needs to be changed instead of hundreds.