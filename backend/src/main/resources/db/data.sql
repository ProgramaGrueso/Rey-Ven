-- Datos maestros de REY-VEN (carta real tomada de reyven.ola.click, APF1)
INSERT INTO rol (nombre) VALUES ('PROPIETARIO'), ('MESERO'), ('COCINA');

INSERT INTO categoria (nombre, orden) VALUES
 ('Pollo broaster', 1), ('Hamburguesas', 2), ('Salchipapas', 3),
 ('Platos adicionales', 4), ('Bebidas', 5), ('Jugos de frutas', 6);

INSERT INTO producto (id_categoria, nombre, descripcion, precio, disponible) VALUES
 (1, 'Pecho', 'Pollo broaster parte pecho, con arroz, papas fritas, ensalada y cremas.', 17.00, TRUE),
 (1, 'Encuentro / Entrepierna / Muslo', 'Pollo broaster parte muslo, con arroz, papas fritas, ensalada y cremas.', 16.00, TRUE),
 (1, 'Broaster Pierna', 'Pollo broaster parte pierna, con arroz, papas fritas, ensalada y cremas.', 15.00, TRUE),
 (1, 'Ala', 'Pollo broaster parte ala, con arroz, papas fritas, ensalada y cremas.', 12.00, TRUE),
 (1, 'Ala Doble', 'Doble ala broaster, con arroz, papas fritas, ensalada y cremas.', 20.00, TRUE),
 (1, 'XL Pecho + Ala', 'Pollo broaster pecho y ala, con arroz, papas fritas, ensalada y cremas.', 26.00, TRUE),
 (1, 'XL Pierna + Encuentro', 'Pollo broaster pierna y encuentro, con arroz, papas fritas, ensalada y cremas.', 26.00, TRUE),
 (2, 'Hamburguesa Clásica', 'Carne artesanal casera, jamón inglés, papas fritas, ensalada y cremas.', 10.00, TRUE),
 (2, 'Hamburguesa Chorizo Parrillero', 'Chorizo parrillero, papas fritas, ensalada y cremas.', 10.00, TRUE),
 (2, 'Hamburguesa Pollo Deshilachado', 'Porción de pollo deshilachado, papas, ensalada y cremas.', 12.00, TRUE),
 (2, 'H. Filete de Pechuga de Pollo', 'Filete de pechuga de pollo, jamón inglés, papas, ensalada y cremas.', 14.00, TRUE),
 (2, 'Hamburguesa Royal', 'Carne artesanal casera, queso, huevo frito, papas fritas, ensalada fresca y cremas.', 14.00, TRUE),
 (2, 'Hamburguesa Mixta', 'Carne artesanal, filete de pechuga, jamón inglés, queso, papas, ensalada y cremas.', 16.00, TRUE),
 (2, 'Hamburguesa Doble Muerte', 'Doble carne, doble jamón, doble queso, doble huevo frito, papas, ensalada y cremas.', 20.00, TRUE),
 (2, 'Hamburguesa a lo Pobre', 'Carne artesanal, huevo, plátano frito, papas, ensalada y cremas.', 16.00, TRUE),
 (2, 'Hamburguesa Brutal', 'Carne especial, chuleta ahumada, filete de pechuga, tocino, huevo, jamón, queso, papas y cremas.', 22.00, TRUE),
 (2, 'Hamburguesa La Tóxica', 'Broaster deshuesado, carne, chuleta, chorizo, tocino, huevo, jamón, queso, papas y cremas.', 22.00, FALSE),
 (3, 'Salchipapa Clásica', 'Salchicha ahumada (Vianesa), papas fritas y cremas.', 13.00, TRUE),
 (3, 'Salchi Huevo', 'Salchicha ahumada, huevo frito, papas fritas y cremas.', 15.00, TRUE),
 (3, 'Salchi Frankfurther', 'Salchicha Frankfurther, papas fritas y cremas.', 16.00, TRUE),
 (3, 'Salchi Manía', 'Salchicha ahumada, salchicha Frankfurther, chorizo parrillero y cremas.', 32.00, FALSE),
 (3, 'Salchi Royal', 'Salchicha ahumada, huevo frito, queso danbo, papas fritas y cremas.', 17.00, TRUE),
 (3, 'Salchi Burger', 'Salchicha ahumada, carne de hamburguesa casera, huevo frito, papas y cremas.', 17.00, TRUE),
 (3, 'Salchi Filete', 'Salchicha ahumada, filete de pechuga picada, papas fritas y cremas.', 17.00, TRUE),
 (3, 'Salchi Pollo Deshilachado', 'Salchicha ahumada, pollo deshilachado, papas fritas y cremas.', 17.00, TRUE),
 (3, 'Salchi Pollo Especial', 'Salchicha ahumada, pollo deshilachado, huevo, queso, papas fritas y cremas.', 20.00, TRUE),
 (3, 'Salchi Pollo Rey Ven', 'Vianesa, filete de pechuga en trozos, pollo deshilachado, jamón inglés, papas y cremas.', 25.00, TRUE),
 (3, 'Salchi Ala', 'Salchicha ahumada, ala broaster, papas fritas y cremas.', 18.00, TRUE),
 (3, 'Salchi a lo Pobre', 'Salchicha ahumada, huevo y plátano frito, papas fritas y cremas.', 17.00, TRUE),
 (4, 'Filete de Pechuga a la Plancha', 'Doble filete (150 g), chorizo parrillero, papas fritas, ensalada y cremas.', 17.00, TRUE),
 (4, 'Filete de Pechuga a lo Pobre', 'Filete a la plancha, huevo y plátano frito, arroz, papas, ensalada y cremas.', 20.00, TRUE),
 (4, 'Club Sandwich (House)', 'Pan blanco en cuatro partes con jamón, queso, pollo deshilachado, huevo y papas.', 20.00, FALSE),
 (4, 'Deli Fitness', 'Doble filete a la plancha con porción generosa de ensalada fresca.', 16.00, TRUE),
 (5, 'Coca Cola 600 ml', 'Botella de 600 ml.', 5.00, TRUE),
 (5, 'Inca Kola 600 ml', 'Botella de 600 ml.', 5.00, TRUE),
 (5, 'Agua Loa', 'Botella personal.', 2.00, TRUE),
 (5, 'Agua Vida', 'Botella personal.', 1.50, TRUE),
 (5, 'Concordia', 'Presentación pequeña.', 2.00, TRUE),
 (5, 'Pepsi', 'Presentación pequeña.', 2.00, TRUE),
 (5, '7Up', 'Presentación pequeña.', 2.00, TRUE),
 (6, 'Jugo de Fresa', 'Jugo natural de fresa.', 8.00, TRUE);

INSERT INTO complemento (nombre, tipo) VALUES
 ('Mayonesa', 'CREMA'), ('Kétchup', 'CREMA'), ('Mostaza', 'CREMA'),
 ('Ají de la casa', 'CREMA'), ('Tártara', 'CREMA'), ('Golf', 'CREMA'),
 ('Arroz', 'ACOMPANAMIENTO'), ('Ensalada fresca', 'ACOMPANAMIENTO'), ('Ensalada de repollo', 'ACOMPANAMIENTO');

INSERT INTO plataforma_delivery (nombre) VALUES ('Pedidos Ya'), ('Didi Food');

INSERT INTO medio_pago (nombre) VALUES ('Efectivo'), ('Yape / Plin'), ('Tarjeta'), ('Transferencia');
