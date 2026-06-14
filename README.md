# Ecommerce CLI M5

Aplicación web Jakarta EE (Servlet 6.0 + JSP) desplegada en Tomcat 10.1 con PostgreSQL.

## Tecnologías

- **Backend**: Java 25, Servlet 6.0, JSTL
- **Frontend**: Bootstrap 5.3.8 (dark theme), Bootstrap Icons
- **Base de datos**: PostgreSQL
- **Servidor**: Tomcat 10.1
- **IDE**: Eclipse (proyecto .project/.classpath, sin Maven/Gradle)

## Estructura del proyecto

```
src/main/java/xyz/lorcasdev/
├── controller/          # Servlets (rutas via ?action=...)
├── model/               # POJOs
│   ├── dao/             # Acceso a datos JDBC
│   └── enums/           # Enums de estados
└── util/                # DatabaseConfig, ServletHelper, PasswordUtil, AuthFilter

src/main/webapp/
├── WEB-INF/views/       # JSPs por entidad (list, form, detail)
├── WEB-INF/components/  # Componentes reutilizables (navbar, footer, modals)
└── resources/css|js/    # Estáticos
```

## Configuración de base de datos

1. Ejecutar `schema.sql` (recrea todo el esquema — **destructivo**)
2. Ejecutar `seed.sql` (datos iniciales: usuarios, catálogos, ítems)

Credenciales por defecto en `DatabaseConfig.java`:

- Base de datos: `lorcasdev_dev` en `localhost:5432`

## Usuarios de prueba

| Usuario   | Contraseña   | Rol       |
| --------- | ------------ | --------- |
| admin     | admin123     | ADMIN     |
| comercial | comercial123 | COMERCIAL |

## Autenticación y permisos

El filtro `AuthFilter` protege todas las rutas excepto `/login` y `/register`.

| Sección           | ADMIN                         | COMERCIAL             |
| ----------------- | ----------------------------- | --------------------- |
| Catálogo          | CRUD completo                 | Solo lectura          |
| Ítems             | CRUD completo                 | Solo lectura          |
| Clientes          | CRUD completo                 | Solo el propio        |
| Cotizaciones      | Aprobar/Rechazar              | Crear, editar, enviar |
| Órdenes           | Cambiar estado, asignar slots | Ver propias           |
| Pagos             | Validar/Rechazar              | Realizar pagos        |
| Panel de progreso | Marcar avance                 | Solo ver              |
| Usuarios          | CRUD completo                 | No accede             |

---

## Flujo completo de una orden

### 1. Selección de servicios (COMERCIAL)

1. El comerciale entra a cotizaciones y selecciona servicios del catálogo → se genera un **carrito de compras**
2. Puede agregar ítems opcionales adicionales para los servicios que eligió
3. Con los servicios seleccionados aparece una pantalla donde puede crear la cotización

### 2. Crear cotización

Se crea una cotización con estado **DRAFT** (Borrador). En este punto:

- El **ADMIN** puede ver la cotización y aplicar descuentos
- El **COMERCIAL** puede editarla (agregar/quitar ítems) hasta que la envíe

### 3. Enviar cotización

El comerciale envía la cotización → cambia estado a **SENT** (Enviada). Ya no es editable.

### 4. Aprobar / Rechazar (ADMIN)

- **Aprobar**: Se crea automáticamente una **orden** (PENDING) con los mismos ítems de la cotización
- **Rechazar**: Estado → REJECTED

### 5. Pago inicial (COMERCIAL)

Se libera la opción para que el usuario efectúe el **primer pago (30%)** para poder iniciar la orden. El admin no puede iniciarla si no valida que el pago se realice.

- El cliente efectúa el pago → se genera en estado **PENDING**
- El admin visualiza el pago en la pestaña Pagos → puede **aprobarlo** (PAID) o **rechazarlo** (FAILED)

### 6. Confirmar orden (ADMIN)

El admin puede **confirmar** o **cancelar** la orden → cambia estado a CONFIRMED o CANCELLED.

### 7. Asignar slots de trabajo

Se libera la opción para crear slots de trabajo, llenados automáticamente desde el día en que se crean:

- **Automático**: Llena día por día desde hoy
- **Slots específicos**: Admin selecciona fecha, ítem y horas
- Se solicita confirmación mostrando los días que se usarán
- Los días solo tienen **8 horas disponibles** para asignar (Lun-Sáb, 8:00-16:00)

### 8. Ejecución y avance

Los slots aparecen en el **panel de progreso**, donde el admin va consumiendo los slots para mostrar el avance. El comerciale puede ver el avance en el panel de órdenes.

### 9. Pagos progresivos

| Hito       | Porcentaje | Se desbloquea     | Hard gate                   |
| ---------- | ---------- | ----------------- | --------------------------- |
| Inicial    | 30%        | Al crear la orden | Debe pagarse para confirmar |
| Avance 50% | 30%        | Al ~45% de avance | Bloquea al ~60%            |
| Saldo 100% | 40%        | Al ~85% de avance | Bloquea al ~95%            |

- Al alcanzar ~50% de avance, el panel se **bloquea** hasta que el cliente haga otro pago
- El admin verifica y confirma el pago → se libera el avance
- Al alcanzar ~85%, se bloquea nuevamente hasta el último pago
- Hecho esto, el admin puede culminar el trabajo

### 10. Finalización automática

La orden cambia a **COMPLETED** automáticamente cuando todos los slots están completos + pago 100% PAID.

### Diagrama de estados

```
Cotización (DRAFT)
    │
    ▼ [COMERCIAL envía]
Cotización (SENT)
    │
    ▼ [ADMIN aprueba]
Orden (PENDING)
    │
    ▼ [COMERCIAL paga inicial 30%]
Pago Inicial (PENDING → ADMIN valida → PAID)
    │
    ▼ [ADMIN confirma]
Orden (CONFIRMED)
    │
    ▼ [ADMIN asigna slots]
Orden (IN_PROGRESS) + Slots asignados
    │
    ▼ [ADMIN marca avance] ← Panel de progreso
Avance por slots (completedHours)
    │
    ▼ [COMERCIAL paga 50%] ← Se desbloquea entre 45%-60%
Pago 50% (PENDING → ADMIN valida → PAID)
    │
    ▼ [COMERCIAL paga 100%] ← Se desbloquea entre 85%-95%
Pago 100% (PENDING → ADMIN valida → PAID)
    │
    ▼ [Automático: todos los slots completos + pago 100% PAID]
Orden (COMPLETED)
```

### Cancelación

En cualquier momento antes de COMPLETED, el ADMIN puede cancelar:

- Se liberan los slots asignados
- Los pagos PAID se marcan como REFUNDED

---

## Flujo de cotizaciones (COMERCIAL)

### Crear cotización

1. **Seleccionar catálogos**: El comerciale elige uno o más catálogos
2. **Seleccionar ítems requeridos**: Los ítems marcados como requeridos se agregan automáticamente
3. **Agregar ítems opcionales**: Puede agregar ítems opcionales de los catálogos seleccionados
4. **Crear cotización**: Se crea con estado DRAFT

### Gestionar cotización

- **Editar**: Solo si está en DRAFT. Puede agregar/quitar ítems opcionales
- **Enviar**: Cambia estado a SENT (no editable después)
- **Descuento**: Solo ADMIN puede aplicar descuento (porcentaje o monto fijo)

### Aprobación

- **ADMIN aprueba**: Se crea la orden automáticamente (PENDING) con los ítems de la cotización
- **ADMIN rechaza**: Se cambia estado a REJECTED
- **Expiración**: Si no se envía antes de `valid_until`, se marca como EXPIRED

---

## Flujo de pagos

### Pagos disponibles

| Hito       | Porcentaje | Se desbloquea     | Hard gate                   |
| ---------- | ---------- | ----------------- | --------------------------- |
| Inicial    | 30%        | Al crear la orden | Debe pagarse para confirmar |
| Avance 50% | 30%        | Al 44% de avance  | Bloquea al 60%              |
| Saldo 100% | 40%        | Al 85% de avance  | Bloquea al 95%              |

### Proceso de pago (COMERCIAL)

1. Hace clic en "Pagar" → Selecciona método de pago
2. Se crea el pago con estado **PENDING**
3. El botón de pago desaparece (esperando validación)

### Validación (ADMIN)

Desde el detalle de la orden o la lista de pagos:

- **Aprobar**: Estado → PAID
- **Rechazar**: Estado → FAILED → El botón de pago reaparece para el comercial

### Reembolso

Al cancelar una orden, todos los pagos PAID se marcan automáticamente como REFUNDED.

---

## Panel de progreso (ADMIN)

Ruta: `/order?action=panel`

Muestra todas las órdenes en progreso (IN_PROGRESS) con:

- **Progreso general**: Horas completadas / horas totales (basado en estimatedHours de los ítems)
- **Barras de progreso**: Por orden y por slot individual
- **Control de avance**: Input numérico para marcar horas completadas por slot
- **Botón ⚡**: Completa automáticamente todas las horas de un slot

### Puertas de pago (Payment Gates)

El avance está controlado por pagos:

| Avance | Sin pago inicial | Sin pago 50%  | Sin pago 100% |
| ------ | ---------------- | ------------- | ------------- |
| 0-44%  | Bloqueado        | Permitido     | Permitido     |
| 45-60% | Bloqueado        | Botón visible | Permitido     |
| 61-84% | Bloqueado        | Bloqueado     | Permitido     |
| 85-95% | Bloqueado        | Bloqueado     | Botón visible |
| >95%   | Bloqueado        | Bloqueado     | Bloqueado     |

---

## Sistema de slots de trabajo

### Modelo simplificado

- **Sin tabla availability_slot**: La disponibilidad se calcula dinámicamente
- **Horario**: Lunes a Sábado, 8:00 - 16:00 (8 horas/día)
- **Una assignment por ítem por día**: Constraint UNIQUE(order_item_id, slot_date)

### Asignación automática (Auto-llenar)

1. Admin hace clic en "Auto-llenar"
2. El sistema calcula las horas restantes por ítem
3. Llena día por día desde hoy, respetando capacidad (8h/día)
4. Muestra preview → Admin confirma

### Slot específico

1. Admin hace clic en "Slot específico"
2. Muestra fechas disponibles con capacidad restante
3. Admin selecciona: fecha, ítem, horas a asignar
4. Confirma la asignación

### Cálculo de capacidad

```sql
-- Capacidad disponible por fecha
SELECT date, 8 - SUM(assigned_hours) as remaining
FROM generate_series(hoy, hoy+365, '1 day')
LEFT JOIN order_item_slot ON slot_date = date
WHERE DOW != 0 (no domingos)
GROUP BY date
HAVING remaining > 0
```

---

## Comandos útiles

```bash
# Formatear JSPs
npx prettier --write "src/**/*.jsp"
```

## Notas técnicas

- Los enums de PostgreSQL se manejan con `ps.setObject(i, value, Types.OTHER)`
- `NUMERIC` retorna `BigDecimal` — nunca castear directamente a `Integer`/`Double`
- `schema.sql` ejecuta `DROP SCHEMA public CASCADE` al inicio — destruye todos los datos
- La tabla `orders` es plural, las demás son singulares
- Las contraseñas se hashean con SHA-256 (sin dependencias externas)
- Referencias de transacción: auto-generadas como `TRX-{timestamp}`
- Fechas de slots: calculadas on-the-fly con `generate_series` de PostgreSQL

