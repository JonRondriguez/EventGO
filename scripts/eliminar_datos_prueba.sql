-- Primero reservas, porque dependen de usuario y evento (llaves foráneas)
USE eventgo;

DELETE FROM reserva;
DELETE FROM usuario;
DELETE FROM evento;

ALTER TABLE reserva AUTO_INCREMENT = 1;
ALTER TABLE usuario AUTO_INCREMENT = 1;
ALTER TABLE evento AUTO_INCREMENT = 1;
