CREATE TABLE users (
    id              VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    name            VARCHAR(150) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    password_hash   TEXT,               
    auth_provider   VARCHAR(20) NOT NULL DEFAULT 'email',
    google_id       VARCHAR(100),       
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_google_id UNIQUE (google_id),
    CONSTRAINT chk_users_auth_provider CHECK (auth_provider IN ('email', 'google')),
    CONSTRAINT chk_users_auth_method CHECK (
        (auth_provider = 'google' AND google_id IS NOT NULL)
        OR (auth_provider = 'email' AND password_hash IS NOT NULL)
    )
);

CREATE TABLE refresh_token (
    id              VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    user_id         VARCHAR(36) NOT NULL,
    token           VARCHAR(255) NOT NULL,
    expired_at      TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_refresh_token PRIMARY KEY (id),
    CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uq_refresh_tokens_token UNIQUE (token)
);

CREATE TABLE room_types (
    id                  VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    name                VARCHAR(100) NOT NULL,
    description         TEXT,
    base_price          INTEGER NOT NULL,
    capacity            INT NOT NULL DEFAULT 2,
    room_size           INTEGER NOT NULL,
    bed_type            VARCHAR(20) NOT NULL,
    primary_facilities  VARCHAR(100) NOT NULL,
    facilities          TEXT[],
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_room_types PRIMARY KEY (id),
    CONSTRAINT uq_room_types_name UNIQUE (name),
    CONSTRAINT chk_room_types_base_price CHECK (base_price >= 0),
    CONSTRAINT chk_room_types_capacity CHECK (capacity > 0)
);

CREATE TABLE room_type_images (
    id              VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    room_type_id    VARCHAR(36) NOT NULL,
    cover_url       TEXT NOT NULL,
    image_urls      TEXT[] NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_room_type_images PRIMARY KEY (id),

    CONSTRAINT fk_room_type_images_room_type
        FOREIGN KEY (room_type_id)
        REFERENCES room_types (id),

    CONSTRAINT uq_room_type_images_room_type
        UNIQUE (room_type_id)
);


CREATE TABLE rooms (
    id              VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    room_type_id    VARCHAR(36) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_rooms PRIMARY KEY (id),
    CONSTRAINT fk_rooms_room_type FOREIGN KEY (room_type_id) REFERENCES room_types (id),
    CONSTRAINT chk_rooms_status CHECK (status IN ('AVAILABLE', 'OCCUPIED'))
);


CREATE TABLE bookings (
    id                  VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    user_id             VARCHAR(36) NOT NULL,

    guest_name          VARCHAR(150) NOT NULL,
    guest_email         VARCHAR(150),
    guest_phone         VARCHAR(30),
    guest_id_number     VARCHAR(50),
    
    room_type_name      VARCHAR(100) NOT NULL,

    check_in_plan       TIMESTAMPTZ NOT NULL,
    check_out_plan      TIMESTAMPTZ NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount        INTEGER NOT NULL,
    tax_amount          INTEGER NOT NULL,
    sub_total           INTEGER NOT NULL,

    qr_code             VARCHAR(100),       

    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_bookings PRIMARY KEY (id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uq_bookings_qr_code UNIQUE (qr_code),
    CONSTRAINT chk_bookings_dates CHECK (check_out_plan > check_in_plan),
    CONSTRAINT chk_bookings_status CHECK (
        status IN ('PENDING', 'CONFIRMED', 'CANCELLED')
    ),
    CONSTRAINT chk_bookings_total_amount CHECK (total_amount >= 0),
    CONSTRAINT chk_bookings_tax_amount CHECK (tax_amount >= 0),
    CONSTRAINT chk_bookings_sub_total CHECK (sub_total >= 0)
);

CREATE TABLE booking_rooms (
    id                  VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    booking_id          VARCHAR(36) NOT NULL,
    room_id             VARCHAR(36) NOT NULL,
    price_per_night     INTEGER NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_booking_rooms PRIMARY KEY (id),
    CONSTRAINT fk_booking_rooms_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_booking_rooms_room FOREIGN KEY (room_id) REFERENCES rooms (id),
    CONSTRAINT uq_booking_rooms_booking_room UNIQUE (booking_id, room_id),
    CONSTRAINT chk_booking_rooms_price CHECK (price_per_night >= 0)
);


CREATE TABLE payments (
    id                  VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    booking_id          VARCHAR(36) NOT NULL,
    amount              INTEGER ,
    method              VARCHAR(30) ,
    status              VARCHAR(20),
    order_id            VARCHAR(255),
    paid_at             TIMESTAMPTZ,
    snap_token          VARCHAR(255),
    snap_token_expired  TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id)
        REFERENCES bookings (id),
    CONSTRAINT uq_payments_order_id UNIQUE (order_id),
    CONSTRAINT uq_payments_snap_token UNIQUE (snap_token),
    CONSTRAINT chk_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED'))
);


CREATE TABLE invoices (
    id                  VARCHAR(36) NOT NULL DEFAULT gen_random_uuid()::varchar,
    booking_id          VARCHAR(36) NOT NULL,
    user_id             VARCHAR(36) NOT NULL,
    invoice_number      VARCHAR(50) NOT NULL,
    total_amount        INTEGER NOT NULL,
    tax_amount          INTEGER NOT NULL,
    sub_total           INTEGER NOT NULL,
    pdf_url             TEXT,
    issued_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_invoices PRIMARY KEY (id),
    CONSTRAINT fk_invoices_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_invoices_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uq_invoices_booking UNIQUE (booking_id),
    CONSTRAINT uq_invoices_invoice_number UNIQUE (invoice_number),
    CONSTRAINT chk_invoices_total_amount CHECK (total_amount >= 0),
    CONSTRAINT chk_invoices_tax_amount CHECK (tax_amount >= 0),
    CONSTRAINT chk_invoices_sub_total CHECK (sub_total >= 0)
);
