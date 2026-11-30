# citas-admin-api

Web services del **Admin** del centro de terapias (Spring Boot · Java 21 · base `citas_db`).
El equipo construye todo el código siguiendo su guía.

Ramas: `rama-1-login-parametros`, `rama-2-roles`, `rama-3-usuarios`, `rama-4-cuentas-auditoria`.

## Ejecutar en la PC (perfil dev, MySQL de XAMPP)

1. XAMPP: Start en Apache y MySQL. phpMyAdmin → Importar → `database/citas_db.sql`.
2. Con `JAVA_HOME` apuntando a un JDK 21, ejecutar `.\mvnw.cmd spring-boot:run` y abrir http://localhost:8080/.

## Ejecutar en Codespaces (perfil demo, H2 en memoria)

Code → Codespaces → crear sobre la rama. Arranca solo. Puerto 8080 en **Public**.

> El login compara contraseñas en texto plano solo para aprender (todos los usuarios de prueba: `Clave123`).

## Rama 2: roles

El módulo `roles` implementa la sección 5.4 de la guía, con las capas `entity`, `repository`, `dto`, `service` y `controller`.

| Método | Ruta | Respuesta |
| --- | --- | --- |
| GET | `/api/roles` | 200, lista de roles |
| GET | `/api/roles/{id}` | 200 o 404 |
| POST | `/api/roles` | 201, 400 o 409 |
| PUT | `/api/roles/{id}` | 200, 400, 404 o 409 |
| DELETE | `/api/roles/{id}` | 204, 404 o 409 |

POST y PUT reciben, por ejemplo, `{"nombre":"SUPERVISOR"}`. El nombre debe tener entre 3 y 20 caracteres, únicamente letras de `A` a `Z` en mayúsculas o `_`. Los nombres repetidos devuelven 409. Un rol con usuarios no se puede eliminar y devuelve 409. Las respuestas de un rol contienen `id` y `nombre`.

Para ejecutar sin XAMPP, usar el perfil demo (H2 en memoria):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

En Postman, importar `postman/citas-admin-api-andyym.postman_collection.json`. La variable `baseUrl` vale `http://localhost:8080`; se puede cambiar por la URL del Codespace cuando la rama esté publicada. Ejecutar la carpeta completa, en orden, sobre los datos iniciales: hay 22 peticiones, se guarda el id devuelto al crear el rol y se elimina ese rol al terminar. Los cinco roles originales se conservan.

Las pruebas de integración usan una base H2 exclusiva de pruebas y peticiones HTTP reales:

```powershell
.\mvnw.cmd test
```

Validación local realizada: 21 pruebas de integración con H2, más la colección completa (22 peticiones, 31 aserciones) tanto con MySQL (`dev`) como con H2 (`demo`), sin fallos. La ejecución y la captura en Codespaces quedan pendientes de publicar la rama.

Pendiente de coordinación antes de integrar: al preparar esta rama, `main` todavía no contenía las entidades comunes de la sección 5.1. Se incluyeron `roles/entity/Rol.java` y `roles/repository/RolRepository.java` para permitir las pruebas locales. Cuando el integrante 1 aporte las clases comunes, se deben usar su entidad y su repositorio, adaptar los imports si cambia el paquete y conservar los métodos `existsByNombre` y `existsByNombreAndIdNot`. Debe quedar un único mapeo JPA de `roles` y un único repositorio compartido.
