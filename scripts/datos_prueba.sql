-- Ejecutar DESPUÉS de eventgo_mysql.sql
USE eventgo;

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Concierto Rock Sinfónico', 'Orquesta Filarmónica', 1, '2026-12-12 20:00:00', 'Teatro Principal', 25000, 48, 48);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Festival de Jazz al Aire Libre', 'Jazz Quintet', 1, '2026-12-13 17:00:00', 'Parque Central', 15000, 120, 120);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Feria de Tecnología', NULL, 3, '2026-12-18 10:00:00', 'Centro de Eventos', 5000, 12, 12);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Obra de teatro: El Reloj', 'Compañía La Máscara', 2, '2026-12-19 19:30:00', 'Sala Cultural', 12000, 80, 0);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Stand-up: Noche de Humor', 'Varios comediantes', 4, '2027-01-07 21:00:00', 'Teatro Principal', 10000, 30, 30);

INSERT INTO evento (nombre, artista, id_categoria, fecha, lugar, precio, capacidad, cupos_disponibles)
VALUES ('Maratón Solidaria 10K', NULL, 5, '2027-01-17 09:00:00', 'Parque Central', 8000, 200, 200);
