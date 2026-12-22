-- PostgreSQL schema for the movie ticket booking system

CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       name          VARCHAR(100) NOT NULL,
                       email         VARCHAR(150) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       role          VARCHAR(10)  NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN'))
);

CREATE TABLE movies (
                        id           BIGSERIAL PRIMARY KEY,
                        title        VARCHAR(200) NOT NULL,
                        duration_min INT NOT NULL CHECK (duration_min > 0),
                        language     VARCHAR(40)
);

CREATE TABLE screens (
                         id           BIGSERIAL PRIMARY KEY,
                         theatre_name VARCHAR(150) NOT NULL,
                         city         VARCHAR(80)  NOT NULL,
                         name         VARCHAR(40)  NOT NULL
);

CREATE TABLE seats (
                       id        BIGSERIAL PRIMARY KEY,
                       screen_id BIGINT NOT NULL REFERENCES screens(id),
                       row_label VARCHAR(3) NOT NULL,
                       seat_no   INT NOT NULL,
                       UNIQUE (screen_id, row_label, seat_no)
);

CREATE TABLE shows (
                       id        BIGSERIAL PRIMARY KEY,
                       movie_id  BIGINT NOT NULL REFERENCES movies(id),
                       screen_id BIGINT NOT NULL REFERENCES screens(id),
                       starts_at TIMESTAMPTZ NOT NULL,
                       price     NUMERIC(8,2) NOT NULL
);

CREATE TABLE bookings (
                          id         BIGSERIAL PRIMARY KEY,
                          user_id    BIGINT NOT NULL REFERENCES users(id),
                          show_id    BIGINT NOT NULL REFERENCES shows(id),
                          status     VARCHAR(10) NOT NULL CHECK (status IN ('PENDING','CONFIRMED','CANCELLED')),
                          created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                          seat_count INT NOT NULL DEFAULT 0
);

-- One row per seat per show: this is the row two users compete for
CREATE TABLE show_seats (
                            id              BIGSERIAL PRIMARY KEY,
                            show_id         BIGINT NOT NULL REFERENCES shows(id),
                            seat_id         BIGINT NOT NULL REFERENCES seats(id),
                            status          VARCHAR(10) NOT NULL DEFAULT 'AVAILABLE'
                                CHECK (status IN ('AVAILABLE','HELD','BOOKED')),
                            hold_expires_at TIMESTAMPTZ,
                            booking_id      BIGINT REFERENCES bookings(id),
                            version         INT NOT NULL DEFAULT 0,  -- optimistic locking (JPA @Version)
                            UNIQUE (show_id, seat_id)
);