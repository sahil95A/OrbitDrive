# OrbitDrive

OrbitDrive is the backend of a ride-booking app, built with Java and Spring Boot microservices. A passenger can sign up, sign in and book a ride. The system finds drivers within 5 km and makes sure only one driver gets each ride.

It is a backend only, so there are no web pages. You call it with `curl`, Postman or a WebSocket client.

**Demo video (3 minutes, no sound):**

https://github.com/user-attachments/assets/3d53786c-e78c-4b4e-a2b4-03ace271f2b3

## What it does

- **Login:** passenger sign-up and sign-in with Spring Security. Passwords are hashed with BCrypt. The JWT is stored in an HttpOnly cookie.
- **Nearby drivers:** driver locations are stored in Redis, and a geospatial query finds drivers within 5 km.
- **Ride requests:** a new booking is pushed to connected drivers over WebSocket (STOMP).
- **One driver per ride:** if two drivers accept at the same time, one gets the ride and the other gets `409 Conflict`.
- **Reviews:** create, read, update and delete reviews for a booking.
- **Notifications:** each new booking sends a "ride booked" event to Kafka. The notification service reads it and saves a notification for the passenger.
- **Service discovery:** services register with Eureka.

## Services

| Service | Folder | Address | Job |
|---|---|---|---|
| Service discovery | `UberServiceDiscovery` | `localhost:8761` | Eureka server |
| Auth | `UberProject-AuthService-master` | `localhost:8080` | Sign-up, sign-in, JWT |
| Booking | `UberBookingService` | `localhost:7477` | Creates bookings and assigns drivers |
| Location | `UberProject-LocationService` | `localhost:7777` | Saves and finds driver locations |
| Socket | `UberSocketServer` | `localhost:7779` | Talks to drivers over WebSocket |
| Review | `UberReviewService` | `localhost:7476` | Ride reviews |
| Notification | `UberNotificationService` | `localhost:7478` | Reads ride events from Kafka and saves notifications |
| Entity library | `UberProject-EntityService` | none | Shared database classes, used by auth, booking and socket |

```mermaid
flowchart LR
    P[Passenger] -->|HTTP| Auth
    P -->|HTTP| Booking
    P -->|HTTP| Review
    Booking -->|find nearby drivers| Location
    Booking -->|new ride| Socket
    Socket <-->|WebSocket| D[Driver]
    Socket -->|driver accepted| Booking
    Booking -->|ride booked event| Kafka[[Kafka]]
    Kafka --> Notification
    P -->|HTTP| Notification
    Location --> Redis[(Redis)]
    Auth --> MySQL[(MySQL)]
    Booking --> MySQL
    Review --> MySQL
    Notification -->|own database| MySQL
```

**Tech:** Java 17, Spring Boot, Spring Security, Spring Data JPA, MySQL 8, Redis 7, Kafka, Flyway, Eureka, Docker Compose.

## Run it

You need [Docker Desktop](https://www.docker.com/products/docker-desktop/), and it must be running.

```
git clone https://github.com/sahil95A/OrbitDrive.git
cd OrbitDrive
docker compose up --build
```

The first build takes several minutes. Then open <http://localhost:8761>. Six services should show as `UP`: auth, booking, location, notification, review and socket.

- `uber-entity-service` stops right after it starts. This is expected, because it is a library and not a service.
- `http://localhost:8080` shows a 403 error in a browser. This is expected, because there is no web page.
- MySQL uses port 3307 on your computer, so it does not clash with a MySQL you already have.

To stop it, press `Ctrl + C`. To also delete all saved data, run `docker compose down -v`.

## Demo

These commands work in Windows Command Prompt, macOS and Linux. Run them in order, in a new terminal, on an empty database. If you have run the project before, run `docker compose down -v` and start it again first. This deletes the saved data.

### 1. Sign up

```
curl -i -X POST http://localhost:8080/api/v1/auth/signup/passenger -H "Content-Type: application/json" -d "{\"name\":\"Asha\",\"email\":\"asha@example.com\",\"password\":\"test123\",\"phoneNumber\":\"9999999999\"}"
```

Returns `201`. The passenger `id` is `1`. If you sign up again with the same email, it returns `409`.

### 2. Sign in

```
curl -i -c cookies.txt -X POST http://localhost:8080/api/v1/auth/signin/passenger -H "Content-Type: application/json" -d "{\"email\":\"asha@example.com\",\"password\":\"test123\"}"
```

Returns `200` and saves the JWT cookie in `cookies.txt`.

### 3. Check the login

```
curl -i -b cookies.txt http://localhost:8080/api/v1/auth/validate
```

Returns `200`. Without the cookie it returns `401`.

### 4. Add two drivers

There is no driver sign-up API yet, so add them in the database. The password is the local one from `docker-compose.yml`.

```
docker exec uber-mysql mysql -uroot "-psahil#123" uber_db_local -e "INSERT INTO driver (id, created_at, updated_at, name, license_number, is_available) VALUES (1, NOW(), NOW(), 'Ravi', 'DL-001', 1), (2, NOW(), NOW(), 'Meena', 'DL-002', 1)"
```

### 5. Save the driver locations

```
curl -i -X POST http://localhost:7777/api/location/drivers -H "Content-Type: application/json" -d "{\"driverId\":\"1\",\"latitude\":28.61,\"longitude\":77.20}"
curl -i -X POST http://localhost:7777/api/location/drivers -H "Content-Type: application/json" -d "{\"driverId\":\"2\",\"latitude\":28.62,\"longitude\":77.21}"
```

Each returns `201`.

### 6. Find nearby drivers

```
curl -i -X POST http://localhost:7777/api/location/nearby/drivers -H "Content-Type: application/json" -d "{\"latitude\":28.61,\"longitude\":77.20}"
```

Returns `200` with both drivers. Now search from about 20 km away:

```
curl -i -X POST http://localhost:7777/api/location/nearby/drivers -H "Content-Type: application/json" -d "{\"latitude\":28.80,\"longitude\":77.20}"
```

Returns `200` with an empty list.

### 7. Book a ride

```
curl -i -X POST http://localhost:7477/api/v1/booking -H "Content-Type: application/json" -d "{\"passengerId\":1,\"startLocation\":{\"latitude\":28.61,\"longitude\":77.20},\"endLocation\":{\"latitude\":28.70,\"longitude\":77.10}}"
```

Returns `201` with `bookingId` `1` and status `ASSIGNING_DRIVER`.

### 8. Two drivers accept the same ride

Driver 1 accepts:

```
curl -i -X POST http://localhost:7477/api/v1/booking/1 -H "Content-Type: application/json" -d "{\"status\":\"SCHEDULED\",\"driverId\":1}"
```

Returns `200` with status `SCHEDULED`. Driver 2 tries to accept the same ride:

```
curl -i -X POST http://localhost:7477/api/v1/booking/1 -H "Content-Type: application/json" -d "{\"status\":\"SCHEDULED\",\"driverId\":2}"
```

Returns `409`. Driver 1 keeps the ride.

In the real flow, drivers answer over WebSocket and the socket service makes this call for them.

### 9. Review the ride

```
curl -i -X POST http://localhost:7476/api/v1/reviews -H "Content-Type: application/json" -d "{\"bookingId\":1,\"content\":\"Good ride\",\"rating\":4.5}"
```

Returns `201`.

### 10. See the notification from Kafka

```
curl -i http://localhost:7478/api/v1/notifications/passenger/1
```

Returns `200` with the message `Your ride 1 is booked. We are finding a driver.` The booking service did not call the notification service. The event went through Kafka.

To see why this is useful, run `docker stop uber-notification-service`, book another ride (step 7), then run `docker start uber-notification-service`. The event waits in Kafka, and the new notification appears after the service starts.

Delete `cookies.txt` when you finish.

## API

| Method | Address | What it does |
|---|---|---|
| POST | `:8080/api/v1/auth/signup/passenger` | Create a passenger. Returns `409` if the email is already used |
| POST | `:8080/api/v1/auth/signin/passenger` | Sign in and get the JWT cookie |
| GET | `:8080/api/v1/auth/validate` | Check the JWT cookie |
| POST | `:7777/api/location/drivers` | Save a driver's location |
| POST | `:7777/api/location/nearby/drivers` | Find drivers within 5 km |
| POST | `:7477/api/v1/booking` | Create a booking |
| POST | `:7477/api/v1/booking/{bookingId}` | Assign a driver |
| GET, POST | `:7476/api/v1/reviews` | List or create reviews |
| GET, PUT, DELETE | `:7476/api/v1/reviews/{reviewId}` | Read, update or delete one review |
| GET | `:7478/api/v1/notifications/passenger/{passengerId}` | List the notifications of one passenger, newest first |

**WebSocket for drivers** (STOMP over SockJS, at `localhost:7779/ws`):

- Subscribe to `/topic/rideRequest` to receive new rides.
- Send `{"response": true, "bookingId": 1}` to `/app/rideResponse/{driverId}` to accept. Send `false` to reject.

## How one driver per ride works

The booking service assigns a driver with one SQL update that also checks the status:

```sql
UPDATE booking SET booking_status = 'SCHEDULED', driver_id = ?
WHERE id = ? AND booking_status = 'ASSIGNING_DRIVER'
```

MySQL locks the row during the update. The second driver's update waits, then finds that the status has changed, so it updates 0 rows. The service sees 0 and returns `409 Conflict`.

Reading the status first and updating later would not be safe. Both drivers could read `ASSIGNING_DRIVER` before either one saves.

## How the Kafka event works

1. The booking service saves the booking. Then it sends a small JSON message to the `ride-booked` topic: `{"bookingId":1,"passengerId":1,"bookedAt":"..."}`.
2. The topic has 3 partitions. The booking id is the key, so all events of one ride go to the same partition and stay in order.
3. The notification service reads the topic with the consumer group `notification-service` and saves a notification in its own database.

- **Why not a direct HTTP call?** The booking service does not wait for the notification service. If the notification service is down, booking still works and the event waits in Kafka.
- **Same event twice:** Kafka can deliver an event more than once. The consumer checks the booking id first, and the column is unique, so a passenger never gets two notifications for one booking.
- **Kafka is down:** the booking still works after a wait of about 2 seconds, but the event is lost. A common fix is the outbox pattern: save the event in the database together with the booking, and send it later.

## Known limits

- Only the auth service checks the JWT. The other services accept calls without a login.
- Kafka is used only for the "ride booked" event. The socket service still sends a test message to `sample-topic`. All other calls between services use HTTP.
- Ride requests go to all connected drivers, not only the nearby ones.
- The passwords and the JWT secret in this repository are for local use only.
- There are very few automated tests.
