# ProductoApiRest

API REST de productos desarrollada con Java 21 y Spring Boot 3.5.6. El código organiza la aplicación en controladores, servicios, repositorios, entidades, DTO, mapeadores y componentes de seguridad.

## Tecnologías

- Java 21 y Maven
- Spring Boot Web y Spring Data JPA
- H2 en memoria para desarrollo
- Spring Security y JWT
- Jakarta Bean Validation
- MapStruct y Lombok
- JUnit 5 / Spring Boot Test

## Funcionalidades identificadas en el código

- Consulta de productos y consulta por código.
- Creación, actualización completa, actualización parcial y borrado de productos.
- Validación del DTO de producto.
- Relación de productos con fabricantes.
- Registro e inicio de sesión.
- Manejo centralizado de errores.
- Configuración adicional mediante propiedades `config.daw`.

## Requisitos

- JDK 21
- Maven Wrapper incluido

## Ejecutar localmente

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.mvnw.cmd spring-boot:run
```

La configuración actual usa el puerto `8082` y una base de datos H2 en memoria. Hibernate está configurado con `create-drop`, por lo que las tablas se recrean al arrancar y los datos no deben considerarse persistentes. Esta configuración es apropiada para desarrollo, no para producción.

La consola H2 está habilitada en `/h2-console` para desarrollo local y no acepta conexiones remotas. No la expongas en un despliegue público.

La aplicación necesita `JWT_SECRET`, una clave aleatoria codificada en Base64 de al menos 32 bytes, para firmar tokens. Copia `.env.example` a `.env` y sustituye el valor de ejemplo por una clave propia. `.env` está excluido de Git; no subas nunca el secreto. `JWT_EXPIRATION` indica la duración del token en horas (por defecto, 2).

## Endpoints principales

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/api/productos` | Consultar productos |
| `GET` | `/api/productos/{codigo}` | Consultar un producto por código |
| `POST` | `/api/productos` | Crear un producto |
| `PUT` | `/api/productos/{codigo}` | Actualizar un producto |
| `PATCH` | `/api/productos/{codigo}` | Actualización parcial |
| `PATCH` | `/api/productos/dto/{codigo}` | Actualización parcial usando DTO |
| `DELETE` | `/api/productos/{codigo}` | Eliminar un producto |
| `POST` | `/auth/register` | Registrar usuario |
| `POST` | `/auth/login` | Iniciar sesión |

El controlador también contiene rutas auxiliares de configuración y conversión. Consulta las anotaciones de los controladores para confirmar los contratos y los permisos efectivos antes de integrar un cliente.

### Ejemplo de cuerpo para un producto

El DTO usa los campos `nombre`, `precio`, `codigo` y `codigoFabricante`. Este ejemplo ilustra la forma del JSON; debe ajustarse a las validaciones y a los datos disponibles en la base de datos:

```json
{
  "nombre": "Teclado",
  "precio": 129.99,
  "codigo": "123A",
  "codigoFabricante": 1
}
```

## Seguridad y permisos

- Las consultas de productos son públicas.
- Crear productos requiere autenticación.
- Actualizar, actualizar parcialmente y borrar productos requiere el rol `ADMIN`.
- El registro público siempre asigna `ROLE_USER`; el rol enviado por el cliente se ignora.
- Los códigos de producto siguen el formato de tres dígitos y una letra mayúscula (por ejemplo, `123A`).
- Los errores de validación devuelven `400`, los recursos inexistentes `404` y los conflictos de integridad `409`, sin exponer detalles internos del servidor.

## Pruebas

La suite incluye pruebas de servicio para consulta, creación, eliminación y actualizaciones parciales. La automatización de GitHub Actions ejecuta `clean test` con Java 21 en cada push a ramas `main` y `maintenance/**`, y en pull requests hacia `main`.

```bash
./mvnw test
```

## Estructura

```text
src/main/java/es/daw/productoapirest/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── mapper/
├── repository/
├── security/
└── service/
```

## Limitaciones conocidas

- H2 con `create-drop` es una configuración de desarrollo: los datos se recrean al arrancar.
- No se ha configurado una base de datos de producción ni se ha probado un despliegue externo.
- El endpoint de registro crea usuarios normales; la asignación de administradores debe hacerse mediante un proceso controlado, nunca desde el registro público.
