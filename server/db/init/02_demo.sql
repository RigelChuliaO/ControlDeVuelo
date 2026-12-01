-- Datos de demostración. Ningún dato real.
-- DNI de prueba numéricos: la app original convierte el DNI a número (Integer.parseInt).
SET NAMES utf8mb4;

-- 10.0.2.2 es el PC visto desde el emulador de Android.
INSERT INTO licencias (dni, nombre, fecha_ini, fecha_fin, tipo, n_intalaciones, campo_club, pagina_BD) VALUES
('12345678',    'Piloto Demo',     '2024-01-01', '2099-12-31', 'P',   100, 'Requena', 'http://10.0.2.2:8090/millaerea/'),
('87654321', 'Instructor Demo', '2024-01-01', '2099-12-31', 'Ins', 100, 'Requena', 'http://10.0.2.2:8090/millaerea/');

-- Coordenadas aproximadas
INSERT INTO camposvuelo (nom, lat, lon) VALUES
('Requena',        39.4747, -1.0331),
('Cuatro Vientos', 40.3706, -3.7851),
('Casarrubios',    40.2350, -4.0267),
('Ocaña',          39.9375, -3.5033);

INSERT INTO horasdevuelo (forma, matricula, fecha, hora_ini, hora_fin, id_usuario, id_copiloto, comentario, ruta, aterrizajes,
                          latini, lonini, campoini, latfin, lonfin, campofin) VALUES
('N', 'EC-DEM', '2026-11-02', '10:05:00', '11:20:00', '12345678', '',     'Vuelo local',            '', 3, '39.4747', '-1.0331', 'Requena',     '39.4747', '-1.0331', 'Requena'),
('N', 'EC-DEM', '2026-11-09', '09:30:00', '11:45:00', '12345678', '',     'Travesía a Ocaña',       '', 1, '39.4747', '-1.0331', 'Requena',     '39.9375', '-3.5033', 'Ocaña'),
('I', 'EC-INS', '2026-11-16', '16:00:00', '17:10:00', '87654321', '12345678', 'Instrucción tomas y despegues', '', 6, '39.4747', '-1.0331', 'Requena', '39.4747', '-1.0331', 'Requena'),
('N', 'EC-DEM', '2026-11-23', '11:00:00', '12:30:00', '12345678', '',     'Vuelta a Requena',       '', 1, '39.9375', '-3.5033', 'Ocaña',       '39.4747', '-1.0331', 'Requena');
