# Smart Campus API

A RESTful API for managing university smart campus rooms and sensors using JAX-RS (Jersey) with in-memory storage.

## API Design Overview

The API follows REST principles with a clear resource hierarchy:

- `/api/v1/rooms` - Manage rooms
- `/api/v1/sensors` - Manage sensors
- `/api/v1/sensors/{id}/readings` - Manage sensor readings (nested resource)

## Build & Run Instructions

### Prerequisites

- Java 11 or higher
- Maven 3.6+

### Steps

1. **Clone the repository**

   ```bash
   git clone <your-repo-url>
   cd smartcampus-api

   ```

2. **Build the project**
   mvn clean compile

3. Run the server
   mvn exec:java

4. Server will start at: http://localhost:8080/api/v1/

### Curl Commands

# Base URL

$base = "http://localhost:8080/api/v1"

1. **_ Discovery Endpoint _**
   $discoveryStatus = curl.exe -sS -o .\discovery-response.json -w "%{http_code}" -X GET "$base/"
   "discoveryStatus=$discoveryStatus"
   Get-Content .\discovery-response.json -Raw

2. **_ Create a Room _**
   @'
   {"name":"Lab 101","building":"Engineering","floor":1}
   '@ | Set-Content -Path .\room.json -NoNewline

   $roomStatus = curl.exe -sS -o .\room-response.json -w "%{http_code}" -X POST "$base/rooms" -H "Content-Type: application/json" --data-binary "@.\room.json"
   "roomStatus=$roomStatus"
   Get-Content .\room-response.json -Raw

   if ($roomStatus -eq "201") {
   $roomId = (Get-Content .\room-response.json -Raw | ConvertFrom-Json).id
   "roomId=$roomId"
   } else {
   "Room creation failed."
   }

3. **_ Get All Rooms _**
   $roomsStatus = curl.exe -sS -o .\rooms-response.json -w "%{http_code}" -X GET "$base/rooms"
   "roomsStatus=$roomsStatus"
   Get-Content .\rooms-response.json -Raw

4. **_ Create a Sensor _**
   @"
   {"type":"CO2","roomId":"$roomId"}
   "@ | Set-Content -Path .\sensor.json -NoNewline

   $sensorStatus = curl.exe -sS -o .\sensor-response.json -w "%{http_code}" -X POST "$base/sensors" -H "Content-Type: application/json" --data-binary "@.\sensor.json"
   "sensorStatus=$sensorStatus"
   Get-Content .\sensor-response.json -Raw

   if ($sensorStatus -eq "201") {
   $sensorId = (Get-Content .\sensor-response.json -Raw | ConvertFrom-Json).id
   "sensorId=$sensorId"
   } else {
   "Sensor creation failed."
   }

5. **_ Get all Sensors _**
   $roomsListStatus = curl.exe -sS -o .\rooms-list-response.json -w "%{http_code}" -X GET "$base/rooms"
   "roomsListStatus=$roomsListStatus"
   Get-Content .\rooms-list-response.json -Raw

### Answers to Coursework Questions

Part 1: Service Architecture & Setup

Question 1
**_In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions._**

By default, JAX-RS creates a new instance of the resource class for every incoming request. It does not treat the resource as a singleton. This means each request gets its own fresh copy of the RoomResource object.

However, our actual data storage is shared across all requests. If multiple requests try to read or write that shared data at the same time, we can get race conditions, for example, one request deleting a room while another is trying to add a sensor to it.

To prevent data loss and corruption, we use thread-safe data structures like ConcurrentHashMap instead of plain HashMap. This ensures that all concurrent read/write operations are handled safely without breaking the data or causing errors.

Question 2
**_Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?_**

Hypermedia means including links inside API responses that tell the client what actions they can take next. For example, when we fetch a room, the response might include a link like "delete": "/api/v1/rooms/123". This is considered a hallmark of advanced RESTful design because it makes the API self-discoverable. The client doesn't need to guess what to do next as the server tells them.

The main benefit over static documentation is decoupling. With HATEOAS, if the server changes its URL structure, the client just follows the new links from the response instead of breaking. Static documentation becomes outdated the moment the API changes. HATEOAS also reduces the need for clients to hardcode URLs, making the system more flexible and resilient to change.

Part 2: Room Management

Question 1
**_When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing._**

Returning only IDs saves network bandwidth because the response is much smaller. This is great when a client just needs a reference list. For example, showing room names in a dropdown. However, the client then has to make additional requests (one per room) to fetch the full details, which increases latency and server load. This is the classic "N+1 problem".

Returning full room objects sends everything in one go. The client gets all the data immediately with a single request, which simplifies client-side processing. The trade-off is higher bandwidth usage, especially if the list is large or the objects contain nested data like sensor lists.

For this coursewrok the best practice is to provide both options, a summary view (IDs + names)

Question 2
**_Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times._**

Yes, the DELETE operation in my implementation is idempotent.

Here's what happens when a client sends the same DELETE request multiple times:

First request: The room exists. The server deletes it and returns 204 No Content.

Second request: The room no longer exists. The server returns 404 Not Found.

The key point is that the server state does not change after the first request. Whether we send the request once or twice the end result is the same. The room is gone. The second and subsequent requests may return a different status code (404 instead of 204), but that's acceptable because idempotency focuses on the effect on the server's state, not the response itself.

According to the HTTP specification, a DELETE method is idempotent because multiple identical requests have the same effect as a single request. My implementation follows this correctly.

Part 3: Sensors & Filtering

Question 1
**_We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?_**

If a client sends data in a different format, like text/plain or application/xml while the POST method expects application/json, JAX-RS will automatically reject the request and return an HTTP 415 Unsupported Media Type error.

The server checks the Content-Type header of the incoming request. If it doesn't match the value in @Consumes, the request never even reaches our resource method. This happens at the JAX-RS runtime level, before our business logic runs.

This is actually a good thing. It protects the API from receiving incorrect data type. Without @Consumes, JAX-RS would try to interpret any format, which would likely cause parsing exceptions. By declaring @Consumes(MediaType.APPLICATION_JSON), we make our API explicit and self-documenting. Clients know exactly what format we expect, and they get a clear error if they get it wrong

Question 2
**_You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/vl/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?_**

Using @QueryParam is superior than putting the filter in the URL path for several reasons:

- Semantic meaning: Query parameters are meant for filtering and sorting collections. Path parameters identify specific resources. /sensors/type/CO2 incorrectly suggests there is a resource named "CO2" inside "type" – which is misleading.

- Optionality: Query parameters are naturally optional. With path parameters, you'd need separate endpoints for filtered vs unfiltered results (e.g., /sensors and /sensors/type/CO2). Query params handle both with one endpoint.

- Multiple filters: Query parameters easily combine – /sensors?type=CO2&status=ACTIVE&floor=2. Path parameters would require complex, nested, or hard-to-maintain URL structures like /sensors/type/CO2/status/ACTIVE.

- Order independence: With query params, order doesn't matter (?type=CO2&status=ACTIVE is the same as ?status=ACTIVE&type=CO2). Path parameters impose a strict order.

- Caching and tooling: Most web caches and API gateways treat query parameters as cache keys properly. Path-based filters create many unique URLs that are harder to manage.

Path parameters identify resources while query parameters filter collections. Mixing them up breaks REST conventions and creates a less maintainable API.

part 4: Deep Nesting with Sub-Resources

Question 1
**_Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?_**

The Sub-Resource Locator pattern is basically about keeping our code clean by splitting responsibilities. Instead of putting everything related to sensors like readings, history and other details into one big SensorResource class, we move specific parts into their own classes. For example, when someone needs sensor readings, SensorResource simply passes that request to SensorReadingResource.

This makes the code much easier to understand and work with. Each class focuses on one thing, so we don’t end up with a huge file full of unrelated methods. It also becomes easier to test and update, because changes in one part (like readings) won’t accidentally affect other parts of the system.

In larger APIs, this approach helps a lot because it prevents your code from becoming messy and hard to manage. Everything stays organized, readable, and scalable as the project grows.

Part 5

Question 1
**_Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?_**

A 404 error means "the thing you asked for doesn't exist at this web address." But in this case, the web address is fine, the sensor endpoint exists. The problem is that the roomId inside our JSON points to a room that isn't there. That's a semantic issue, not a missing page. So HTTP 422 is more accurate because it says "I understand your request format, but the data you sent doesn't make sense based on my business rules."

Question 2
**_From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?_**

From a security point of view, showing Java stack traces to users is a bad idea because it reveals too much about our system. A stack trace can show your class names, file paths and how our code is structured, which are things users don’t need to see.

An attacker can use this information to understand how our application works and look for weak spots. They might figure out what technologies or libraries we are using and try to exploit known issues in them.

Question 3
**_Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?_**

Putting Logger.info() inside every single resource method is repetitive and messy. If we have 20 methods and later want to change the log format or add a new field, we have to update all 20 places. With a JAX-RS filter, we write the logging code once, and it automatically applies to every request. This follows the DRY (Don't Repeat Yourself) principle, keeps our resource classes clean and makes maintenance much easier. Plus, filters can access request and response contexts that we would otherwise have to pass around manually.
#   s m a r t c a m p u s - a p i  
 