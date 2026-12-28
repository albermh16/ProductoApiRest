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

La consola H2 está habilitada en `/h2-console` en la configuración actual. No la expongas en un despliegue público.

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
  "codigo": "A123",
  "codigoFabricante": 1
}
```

## Pruebas

El árbol actual contiene la clase de prueba de contexto de Spring Boot. No se debe interpretar como cobertura de reglas de negocio. La siguiente mejora técnica recomendada es añadir pruebas unitarias del servicio y pruebas de integración de los endpoints principales.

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

## Mejoras pendientes

- Añadir pruebas de negocio y de seguridad.
- Revisar los permisos efectivos de todos los endpoints, especialmente borrado y actualizaciones parciales.
- Mantener la consola H2 restringida al desarrollo.
- Externalizar cualquier secreto y separar la configuración de desarrollo de la de producción.
