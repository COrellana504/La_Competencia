INSERT INTO usuario(nombre, contrasena) VALUES ('secretaria', '{{HASH}}');

INSERT INTO equipo(numero_serie,tipo,marca,modelo,ubicacion,estado,fecha_alta,fecha_baja,procesador,memoria_ram,almacenamiento) VALUES
('SN-PC-001','PC','Dell','OptiPlex 7010','Aula TIC 1','Disponible','{{TODAY}}',NULL,'Intel Core i5','16 GB','512 GB SSD'),
('SN-PC-002','PC','HP','EliteDesk 800','Aula TIC 2','Averiado','{{TODAY}}',NULL,'Intel Core i7','16 GB','256 GB SSD'),
('SN-LAP-001','Portátil','Lenovo','ThinkPad E14','Armario TIC','Prestado','{{TODAY}}',NULL,'AMD Ryzen 5','16 GB','512 GB SSD'),
('SN-LAP-002','Portátil','Acer','TravelMate P2','Armario TIC','Disponible','{{TODAY}}',NULL,'Intel Core i5','8 GB','256 GB SSD'),
('SN-LAP-003','Portátil','Lenovo','IdeaPad Slim 5','Aula TIC 1','Disponible','{{TODAY}}',NULL,'AMD Ryzen 7','16 GB','512 GB SSD'),
('SN-MON-001','Monitor','LG','24MP400','Aula TIC 1','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-MON-002','Monitor','Dell','P2422H','Aula TIC 2','Prestado','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-IMP-001','Impresora','HP','LaserJet Pro 4003','Secretaría','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-TAB-001','Tablet','Samsung','Galaxy Tab A9','Biblioteca','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-TAB-002','Tablet','Samsung','Galaxy Tab S9','Armario TIC','Prestado','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-ARM-001','Armario de Carga','LapCabby','32','Conserjería','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-PAN-001','Pantalla Táctil','Promethean','ActivPanel 65','Salón de actos','De Baja','{{TODAY}}','{{TODAY}}',NULL,NULL,NULL),
('SN-PC-003','PC','HP','ProDesk 600','Aula TIC 3','Disponible','{{TODAY}}',NULL,'Intel Core i5','8 GB','256 GB SSD'),
('SN-PC-004','PC','Dell','OptiPlex 7090','Biblioteca','Averiado','{{TODAY}}',NULL,'Intel Core i7','32 GB','1 TB SSD'),
('SN-LAP-004','Portátil','Acer','Aspire 5','Armario TIC','Disponible','{{TODAY}}',NULL,'AMD Ryzen 5','8 GB','512 GB SSD'),
('SN-LAP-005','Portátil','HP','ProBook 450','Aula TIC 2','Prestado','{{TODAY}}',NULL,'Intel Core i5','16 GB','512 GB SSD'),
('SN-MON-003','Monitor','LG','32UN550','Aula TIC 3','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-IMP-002','Impresora','Epson','EcoTank 4850','Administración','Averiado','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-TAB-003','Tablet','Lenovo','Tab M10','Biblioteca','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-TAB-004','Tablet','Samsung','Galaxy Tab A8','Aula TIC 1','Prestado','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-ARM-002','Armario de Carga','Zioxi','CHG-MOBILE','Patio','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-PAN-002','Pantalla Táctil','BenQ','RE7503','Aula 201','Disponible','{{TODAY}}',NULL,NULL,NULL,NULL),
('SN-PC-005','PC','Lenovo','ThinkCentre M90','Secretaría','Disponible','{{TODAY}}',NULL,'Intel Core i7','16 GB','512 GB SSD'),
('SN-LAP-006','Portátil','Dell','Latitude 5440','Departamento TIC','Disponible','{{TODAY}}',NULL,'Intel Core i7','16 GB','512 GB SSD');

INSERT INTO arrendatario(correo,nombre) VALUES
('ana.lopez@iesquevedo.example','Ana López'),
('javier.ruiz@iesquevedo.example','Javier Ruiz'),
('lucia.martin@iesquevedo.example','Lucía Martín'),
('diego.sanz@iesquevedo.example','Diego Sanz'),
('sofia.gomez@iesquevedo.example','Sofía Gómez'),
('pablo.torres@iesquevedo.example','Pablo Torres'),
('laura.navarro@iesquevedo.example','Laura Navarro'),
('marcos.vera@iesquevedo.example','Marcos Vera');

INSERT INTO profesor(id_arrendatario,departamento) VALUES
(1,'Matemáticas'),(2,'Tecnología'),(3,'Lengua y Literatura'),(4,'Informática');
INSERT INTO alumno(id_arrendatario,grupo) VALUES
(5,'3.º ESO A'),(6,'4.º ESO B'),(7,'1.º Bachillerato A'),(8,'2.º ESO C');

INSERT INTO prestamo(id_equipo,id_arrendatario,fecha_prestamo,fecha_limite,fecha_devolucion) VALUES
(3,1,'{{OVERDUE}}','{{YESTERDAY}}',NULL),
(7,5,'{{TODAY}}','{{LIMIT_TODAY}}',NULL),
(10,2,'{{TODAY}}','{{LIMIT_WEEK}}',NULL),
(13,6,'{{TODAY}}','{{LIMIT_WEEK}}',NULL),
(16,3,'{{TODAY}}','{{LIMIT_WEEK}}',NULL),
(20,7,'{{OVERDUE}}','{{YESTERDAY}}','{{TODAY}}');

INSERT INTO incidencia(id_equipo,id_arrendatario,descripcion,estado,fecha_apertura,fecha_cierre,solucion) VALUES
(2,1,'No arranca el equipo','Nueva','{{YESTERDAY}}',NULL,NULL),
(8,4,'La impresora deja la página sin tinta','Siendo Atendida','{{OVERDUE}}',NULL,NULL),
(12,3,'La pantalla táctil no responde','Cerrada','{{OVERDUE}}','{{YESTERDAY}}','Se sustituyó el controlador táctil'),
(18,2,'Atasco recurrente en el alimentador','Nueva','{{TODAY}}',NULL,NULL),
(14,6,'Se bloquea al iniciar Windows','Siendo Atendida','{{YESTERDAY}}',NULL,NULL),
(17,5,'Puntos de imagen defectuosos','Cerrada','{{OVERDUE}}','{{TODAY}}','Se sustituyó el panel');
