# Medical Drone Dispatch System

This system is a REST API, which exposes endpoints that accept delivery requests
containing delivery coordinates, payload capacity, a delivery identifier, and
some optional environmental controls (e.g. cooling/heating).

This system was initially implemented for Informatics Large Practical course (ILP), and I will
use this for the chosen program to test on Software Testing


# 1.1 Requirements to test for

Req1 [FUNCTIONAL][System test]
The system will accept delivery requests via HTTP GET and POST.

Req2 [FUNCTIONAL][System test]
The path taken by the drone should always avoid restricted regions

Req3 [FUNCTIONAL][unit test]
The system should validate payload capacity and reject any requests that exceed the allowed maximum capacity

Req4 [FUNCTIONAL][unit test]
The system will generate a valid GeoJSON Linestring representing the delivery path

Req5 [ROBUSTNESS][integration test]
Malformed or incomplete requests with invalid fields shall result in HTTP 400 responses

Req6 [PERFORMANCE][system test]
Path calculation should complete within 30 seconds max (taken from specification of ILP)

Req7 [QUALITATIVE][system]
For identical valid inputs, the system shall return deterministic path outputs.

# 1.2 Level of requirements, system, integration, unit.

## System level:
- The system should accept delivery requests via HTTP GET and POST methods
- System should return a valid flightpath, or an appropriate HTTP error response
- Delivery drones must never enter restricted regions

## Unit Level:
- Payload capacity validation shall correctly reject values exceeding the max limit
- Path generation logic should produce a deterministic path from service point to target
- The returned flightpath should be in valid GeoJSON form

## Integration level:
- Requests with invalid or missing mandatory fields (such as delivery location, ID and capacity) shall be rejected with a HTTP 400 level response

## Performance, and security levels:
- As for performance, the system should finish all path calculations under 30 seconds
- As for security, the system does not use persistent storage nor a database, therefore it is not susceptible to common injection-based attacks such as SQL injection. Therefore, security testing will be considered out of scope for this area.

# 1.3 Identifying test approach for chosen attributes. What are the strategies?

## Integration testing:
- This mainly verifies the behaviour of the REST endpoints, and how Spring Boot interacts with invalid inputs, and what responses it creates.
- Negative testing is used to test for malformed request handling.

## Unit testing:
- Used for single validation logic and path generation, mainly testing each small component.
- Boundary value analysis is applied to payload capacity and coordinate ranges. For coordinates, the system checks whether the provided coordinates are within Edinburgh.

## System level testing:
- Used to validate end-to-end request handling, and checks whether the system correctly returns what the user expects (such as correct flight paths and drone assignments).
- Statistical tests can be used to measure whether a response is returned within an appropriate time.

image of flightpath generation example
(Restricted region highlighted as a red box, drone path as a red line, delivery location as 'Delivery 2' marker)

![img.png](img.png)