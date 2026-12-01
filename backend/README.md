# REY-VEN · Sistema de gestión de pedidos (prototipo Java)

Prototipo del Proyecto Final del curso **Análisis y Diseño de Sistemas de Información** (UTP, 2026).
Reemplaza la comanda de papel de REY-VEN (San Luis, Lima) por un registro digital que llega al instante a la pantalla de cocina.

## Arquitectura

| Capa | Paquete | Patrón |
| --- | --- | --- |
| Presentación | `templates/` (Thymeleaf) · `controller.web` · `controller.api` | **MVC**: vistas + controladores |
| Lógica de negocio | `service` | **Capas**: reglas, transacciones y máquina de estados |
| Acceso a datos | `dao` (interfaces) · `dao.jdbc` (implementaciones JdbcTemplate) | **DAO** |
| Modelo | `model` | Clases de entidad del modelo conceptual (APF2) |
| Base de datos | `resources/db/schema.sql` | MySQL 8 · 14 tablas |

## Ejecutar

Requiere Java 17 o superior y Maven.

```bash
# Demostración sin instalar nada (H2 en memoria en modo MySQL, con pedidos simulados)
mvn spring-boot:run
# → http://localhost:8090

# Producción con MySQL 8
docker compose up --build
```

Usuarios de demostración (clave `reyven2026`): `aldo` (propietario), `atencion` (mesero), `cocina` (cocina).
Cambie las claves antes de usar el sistema en el local.

## Pruebas

```bash
mvn test   # 22 pruebas: unitarias de la máquina de estados e integración de CU01–CU12 contra la BD
```

## Casos de uso implementados

CU01 Registrar pedido en local · CU02 Registrar pedido delivery · CU03 Enviar a cocina · CU04 Visualizar pedidos en cocina ·
CU05 Actualizar estado · CU06 Modificar o cancelar · CU07 Registrar pago y boleta · CU08 Arqueo de caja ·
CU09 Gestionar carta · CU10 Gestionar usuarios · CU11 Indicadores (KPI) · CU12 Iniciar sesión.
