# Ticket Booking System

A full-stack movie ticket booking app. Users browse shows, pick seats on a seat map, hold them for 5 minutes and pay. Admins manage movies, screens and shows.

The main goal of the project: **two people can never book the same seat, even when they click at the same instant.**

## Screenshots

![Movie list](docs/screenshots/home.png)
![Seat map](docs/screenshots/seats.png)
![My bookings](docs/screenshots/my-bookings.png)

## Features

- Register and log in with JWT. Roles: `USER` and `ADMIN`
- Admin screen to add movies, screens (seats are generated automatically) and shows
- Seat map per show with live status: available, held, booked
- 5-minute seat hold with a countdown, then mock payment or cancel
- Expired holds are released automatically
- "My bookings" page with seats and total paid
- Users can only pay for or cancel their own bookings

## How double booking is prevented

Each show has one `show_seats` row per seat. To claim seats, the service runs **one atomic SQL update**:

> mark these seats as HELD, but only the ones that are still available, or whose hold has expired

PostgreSQL locks each row while that statement runs, so when two requests race for the same seat, only one update succeeds. If the number of updated rows is less than the number of seats requested, the whole transaction is rolled back and the API returns `409 Conflict`. No seat is ever left half-held.

Other details:

- A unique constraint on `(show_id, seat_id)` backs this up at the database level
- Pay and cancel lock the booking row (`SELECT ... FOR UPDATE`) so they can't run at the same time
- A `@Version` column on seats supports optimistic locking
- A scheduled job releases expired holds every minute, and the seat map also treats expired holds as available straight away

**Proof:** `ConcurrentBookingTest` fires 20 simultaneous requests at the same seat. Exactly one succeeds and the other 19 receive `409`.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA |
| Database | PostgreSQL |
| Frontend | React, Vite, React Router |
| Tooling | Maven, Docker, Docker Compose |

## Run it with Docker

You need Docker Desktop.

```bash
git clone https://github.com/chandr048/ticket-booking-system.git
cd ticket-booking-system
cp .env.example .env      # on Windows PowerShell: Copy-Item .env.example .env
```

Open `.env` and set your own `DB_PASSWORD` and `JWT_SECRET` (at least 32 characters), then:

```bash
docker compose up --build
```

Open http://localhost:3000 and register an account.

To make yourself an admin (the role is stored in the token, so log in again afterwards):

```bash
docker compose exec db psql -U postgres -d ticketbooking -c "update users set role='ADMIN' where email='you@example.com';"
```

To start again from an empty database: `docker compose down -v`.

## Run it locally without Docker

1. Create a PostgreSQL database named `ticketbooking` and run `database/schema.sql` on it
2. Set the environment variables `DB_PASSWORD` and `JWT_SECRET`
3. Start the backend: `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`)
4. Start the frontend: `cd frontend && npm install && npm run dev`, then open http://localhost:5173

## API overview

| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Public |
| GET | `/api/movies`, `/api/shows`, `/api/shows/{id}/seats`, `/api/screens` | Public |
| POST | `/api/movies`, `/api/screens`, `/api/shows` | Admin |
| POST | `/api/bookings` | Logged in. Holds seats, `409` if taken |
| POST | `/api/bookings/{id}/pay`, `/api/bookings/{id}/cancel` | Owner of the booking |
| GET | `/api/bookings/mine` | Logged in |

## Tests

```bash
./mvnw test
```

The concurrency test needs a running PostgreSQL database and the `DB_PASSWORD` and `JWT_SECRET` variables set.

## What I would add next

- Real payment gateway integration and refunds for confirmed bookings
- Redis for seat holds in a multi-server setup
- Email confirmation and downloadable tickets
- Tests on a separate throwaway database with Testcontainers
## Tests

```bash
./mvnw test
```

Tests run on a separate PostgreSQL database named `ticketbooking_test`, which is reset from `database/schema.sql` on every run. Create that database first and set `DB_PASSWORD`.