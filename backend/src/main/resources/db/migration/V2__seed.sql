
-- INSERT INTO users (id, name, email, password_hash, auth_provider, google_id)
-- VALUES (
--     '11111111-1111-1111-1111-111111111111',
--     'Budi Santoso',
--     'budi@example.com',
--     'password123', 
--     'email',
--     NULL
-- );

INSERT INTO room_types (id, name, description, base_price, capacity, room_size, bed_type, primary_facilities, facilities)
VALUES
(
    '22222222-2222-2222-2222-222222222221',
    'Standard Room',
    'Kamar elegan dengan seni dinding bunga teratai berukuran besar dan pemandangan kolam/taman lewat tirai kaca lantai penuh.',
    500000,
    2,
    22,
    'Queen Bed',
    'Free WiFi, AC, TV 32"',
    ARRAY['Free WiFi', 'Air Conditioner', 'Smart TV 32 inch', 'Hot Shower', 'Sarapan Pagi']
),
(
    '22222222-2222-2222-2222-222222222222',
    'Superior Room',
    'Kamar bergaya villa tropis dengan plafon kayu berbalut anyaman bambu dan pintu kaca langsung ke taman privat.',
    750000,
    2,
    28,
    'Queen Bed',
    'Free WiFi, AC, TV 40", Balkon Taman',
    ARRAY['Free WiFi', 'Air Conditioner', 'Smart TV 40 inch', 'Balkon Taman Privat', 'Hot Shower', 'Sarapan Pagi']
),
(
    '22222222-2222-2222-2222-222222222223',
    'Deluxe Room',
    'Kamar modern dengan area duduk sofa terpisah, lantai marmer, dan pencahayaan hangat dari lampu dinding.',
    1100000,
    2,
    34,
    'King Bed',
    'Free WiFi, AC, TV 48", Sofa',
    ARRAY['Free WiFi', 'Air Conditioner', 'Smart TV 48 inch', 'Sofa Area', 'Mini Bar', 'Hot Shower', 'Sarapan Pagi']
),
(
    '22222222-2222-2222-2222-222222222224',
    'Suite Room',
    'Suite di lantai tinggi dengan jendela panorama kota dari lantai ke langit-langit, meja kerja, dan area duduk di tepi jendela.',
    2200000,
    4,
    48,
    'King Bed',
    'Free WiFi, AC, TV 55", City View',
    ARRAY['Free WiFi', 'Air Conditioner', 'Smart TV 55 inch', 'City View', 'Meja Kerja', 'Mini Bar', 'Bathtub', 'Sarapan Pagi']
);

INSERT INTO room_type_images (room_type_id, cover_url, image_urls)
VALUES
(
    '22222222-2222-2222-2222-222222222221', 
    '/upload/images/standart.webp',
    ARRAY[
        '/upload/images/superior.jpg',
        '/upload/images/duluxe.jpg',
        '/upload/images/suite.webp'
    ]
),
(
    '22222222-2222-2222-2222-222222222222', 
    '/upload/images/superior.jpg',
    ARRAY[
      '/upload/images/standart.webp',
      '/upload/images/duluxe.jpg',
      '/upload/images/suite.webp'
    ]
),
(
    '22222222-2222-2222-2222-222222222223', 
        '/upload/images/duluxe.jpg',
    ARRAY[
        '/upload/images/standart.webp', 
        '/upload/images/superior.jpg',
        '/upload/images/suite.webp'
    ]
),
(
    '22222222-2222-2222-2222-222222222224', 
        '/upload/images/suite.webp',
    ARRAY[
        '/upload/images/standart.webp',
        '/upload/images/superior.jpg',
        '/upload/images/duluxe.jpg'
    ]
);

INSERT INTO rooms (room_type_id, status)
SELECT room_type_id, 'AVAILABLE'
FROM (
    VALUES
        ('22222222-2222-2222-2222-222222222221'), 
        ('22222222-2222-2222-2222-222222222221'),
        ('22222222-2222-2222-2222-222222222221'),
        ('22222222-2222-2222-2222-222222222222'), 
        ('22222222-2222-2222-2222-222222222222'),
        ('22222222-2222-2222-2222-222222222222'),
        ('22222222-2222-2222-2222-222222222223'), 
        ('22222222-2222-2222-2222-222222222223'),
        ('22222222-2222-2222-2222-222222222223'),
        ('22222222-2222-2222-2222-222222222224'),
        ('22222222-2222-2222-2222-222222222224'),
        ('22222222-2222-2222-2222-222222222224')
) AS t(room_type_id);