-- Usuarios de prueba (admin123 / comercial123)
INSERT INTO app_user (username, password_hash, email, full_name, role, is_active) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin@lorcasdev.com', 'Administrador', 'admin', true),
('comercial', 'e7fe30c4c1efcaeeacfc35ffbebdc95989cea70c1a9867e57f23edd87f0f89e8', 'comercial@lorcasdev.com', 'Vendedor Comercial', 'comercial', true);

INSERT INTO customer (user_id, company_name, phone, address) VALUES
(2, 'Kiosko SpA', '+56911111111', 'Av. Principal 123, Santiago');

INSERT INTO catalog (
    name,
    description,
    image_url
)
VALUES 
('Desarrollo Web', 'Diseño y desarrollo de sitios web modernos, landing pages y aplicaciones web.', 'uploads/service-1.jpg'),
('Automatización de procesos', 'Automatización de tareas repetitivas mediante scripts e integraciones entre sistemas.', 'uploads/service-2.jpg'),
('Análisis de datos', 'Análisis exploratorio, visualización de datos y generación de insights para la toma de decisiones.', 'uploads/service-3.jpg'),
('Desarrollo de software', 'Desarrollo de aplicaciones a medida, backend, frontend o sistemas completos.', 'uploads/service-4.jpg'),
('Soporte técnico', 'Resolución de problemas técnicos, mantenimiento y asistencia a usuarios o sistemas.', 'uploads/service-5.jpg'),
('Administración de servidores', 'Configuración, mantenimiento y monitoreo de servidores y servicios en la nube.', 'uploads/service-6.jpg'),
('Creación de bots', 'Desarrollo de bots para automatización (WhatsApp, Telegram, Discord, etc.).', 'uploads/service-7.jpg'),
('Asesoría tecnológica', 'Consultoría para definición de arquitectura, herramientas y estrategias tecnológicas.', 'uploads/service-8.jpg'),
('Integración IA', 'Implementación de soluciones con inteligencia artificial (chatbots, análisis, automatización inteligente).', 'uploads/service-9.jpg');

INSERT INTO item (name, description, base_unit_price, base_estimated_hours, is_active) VALUES
('Kickoff meeting', 'Reunión inicial para alinear objetivos, alcance, plazos y forma de trabajo del proyecto.', 20000, 1, TRUE),
('Levantamiento de requerimientos', 'Análisis y recopilación de necesidades funcionales y técnicas del cliente.', 70000, 4, TRUE),
('Landing page', 'Página única orientada a presentar un producto, servicio o campaña específica.', 150000, 10.00, TRUE),
('Diseño básico', 'Diseño visual simple basado en estructura estándar, priorizando claridad y rapidez de entrega.', 70000, 4.00, TRUE),
('Desarrollo frontend', 'Implementación de la interfaz de usuario, navegación y componentes visuales del sistema.', 200000, 12.00, TRUE),
('Desarrollo backend', 'Construcción de lógica de negocio, base de datos, autenticación y servicios del sistema.', 250000, 14.00, TRUE),
('SEO básico', 'Configuración inicial de etiquetas, estructura, indexación y buenas prácticas de posicionamiento.', 60000, 3.00, TRUE),
('Soporte por hora', 'Soporte técnico correctivo o evolutivo cobrado por bloque de horas.', 25000, 1.00, TRUE),
('Garantía', 'Cobertura de corrección de errores posteriores a la entrega dentro de un período definido.', 50000, 8.00, TRUE),
('Documentación técnica', 'Documentación de arquitectura, instalación, uso técnico o mantenimiento de la solución.', 70000, 4.00, TRUE),
('Integración con API', 'Conexión con servicios externos mediante API para intercambio de información o automatización.', 120000, 6.00, TRUE),
('Capacitación', 'Sesión de formación para el uso o administración de la solución entregada.', 60000, 2.00, TRUE),
('Despliegue en servidor', 'Publicación y configuración inicial del sistema en hosting, VPS o nube.', 90000, 4.00, TRUE),
('Monitoreo y mantenimiento', 'Configuración básica de monitoreo de disponibilidad, errores o consumo de recursos.', 80000, 4.00, TRUE),
('Chatbot con IA', 'Implementación de asistente conversacional con IA para consultas, apoyo comercial o soporte.', 220000, 12.00, TRUE),
('Dashboard BI', 'Creación de panel de indicadores y visualizaciones para análisis y toma de decisiones.', 180000, 10.00, TRUE),
('Mantenimiento mensual', 'Servicio periódico de mantenimiento preventivo, ajustes menores y revisión técnica.', 120000, 5.00, TRUE),
('Optimización de rendimiento', 'Mejora de tiempos de carga, consultas, recursos y desempeño general del sistema.', 110000, 5.00, TRUE),
('Formulario de contacto', 'Implementación de formulario para captura de consultas o leads con validaciones básicas.', 40000, 2.00, TRUE),
('Autenticación de usuarios', 'Sistema de registro, inicio de sesión y control de acceso para usuarios.', 100000, 5.00, TRUE),
('Panel de administración', 'Módulo interno para gestionar contenido, usuarios, datos u operaciones del sistema.', 180000, 10.00, TRUE),
('Automatización con scripts', 'Desarrollo de scripts para ejecutar tareas repetitivas de forma automática.', 90000, 4.00, TRUE),
('Integración con WhatsApp o Telegram', 'Conexión del sistema con canales de mensajería para automatización o atención.', 140000, 7.00, TRUE),
('Limpieza y preparación de datos', 'Depuración, transformación y estructuración de datos para análisis o automatización.', 100000, 5.00, TRUE),
('Modelo IA preentrenado', 'Integración de un modelo existente para clasificación, generación o asistencia inteligente.', 160000, 8.00, TRUE),
('Clasificación automática de tickets', 'Automatización de categorización o priorización de tickets mediante reglas o IA.', 150000, 7.00, TRUE),
('Backup y recuperación', 'Configuración básica de respaldos y procedimientos de restauración.', 90000, 5.00, TRUE),
('Instalación y configuración', 'Instalación de sistema operativo y configuración inicial de servidores.', 50000, 4.00, TRUE),
('Gestión de servicios', 'Configuración de servicios web, bases de datos, correo, contenedores, etc.', 40000, 4.00, TRUE),
('Cloud y virtualización', 'Diseño e implementación de arquitectura en la nube o entornos virtualizados.', 120000, 6.00, TRUE);

INSERT INTO catalog_item (catalog_id, item_id, is_optional, complexity_level, price_override, hours_override) VALUES
-- 1. Desarrollo Web
(1, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(1, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(1, 3, FALSE,  'medium', NULL, NULL),   -- Landing page
(1, 4, FALSE,  'medium', NULL, NULL),   -- Diseño básico
(1, 13, FALSE, 'medium', NULL, NULL),   -- Despliegue en servidor
(1, 5,  TRUE, 'high',   100000, 10),    -- Desarrollo frontend
-- 2. Automatización de procesos
(2, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(2, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(2, 22, FALSE, 'medium', NULL, NULL),   -- Automatización con scripts
-- 3. Análisis de datos
(3, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(3, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(3, 16, FALSE, 'medium', NULL, NULL),   -- Dashboard BI
(3, 24, FALSE, 'medium', NULL, NULL),   -- Limpieza y preparación de datos
-- 4. Desarrollo de software
(4, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(4, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(4, 5, FALSE,  'high',   NULL, NULL),   -- Desarrollo frontend
(4, 6, FALSE,  'high',   NULL, NULL),   -- Desarrollo backend
-- 5. Soporte técnico
(5, 8, FALSE,  'low',    NULL, NULL),   -- Soporte por hora
-- 6. Administración de servidores
(6, 29, FALSE, 'medium', NULL, NULL),   -- Gestión de servicios
(6, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(6, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(6, 14, FALSE, 'medium', NULL, NULL),   -- Monitoreo
(6, 27, FALSE, 'medium', NULL, NULL),   -- Backup y recuperación
(6, 28, FALSE, 'medium', NULL, NULL),   -- Instalación y configuración
-- 7. Creación de bots
(7, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(7, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(7, 15, FALSE, 'high',   NULL, NULL),   -- Chatbot con IA
-- 8. Asesoría tecnológica
(8, 1, FALSE,  'low',    15000, 1.00),  -- Kickoff meeting
(8, 2, FALSE,  'medium', 50000, 3.00),  -- Levantamiento de requerimientos
-- 9. Integración IA
(9, 1, FALSE,  'low',    NULL, NULL),   -- Kickoff meeting
(9, 2, FALSE,  'medium', NULL, NULL),   -- Levantamiento de requerimientos
(9, 25, FALSE, 'high',   NULL, NULL);   -- Modelo IA preentrenado

-- Recalcular price y estimated_base_hours de los catálogos
UPDATE public.catalog c SET price = x.calculated_price, estimated_base_hours = x.calculated_hours
FROM (
    SELECT ci.catalog_id,
           SUM(COALESCE(ci.price_override, i.base_unit_price)) AS calculated_price,
           SUM(COALESCE(ci.hours_override, i.base_estimated_hours)) AS calculated_hours
    FROM public.catalog_item ci JOIN public.item i ON i.id = ci.item_id
    WHERE ci.is_active = TRUE
    GROUP BY ci.catalog_id
) x WHERE c.id = x.catalog_id;