# citas-admin-api

Web services del **Admin** del centro de terapias (Spring Boot · Java 21 · base `citas_db`). El equipo construye todo el código siguiendo su guía.

Ramas: `rama-1-login-parametros`, `rama-2-roles`, `rama-3-usuarios`, `rama-4-cuentas-auditoria`.

## Ejecutar en la PC (perfil dev, MySQL de XAMPP)

1. XAMPP: Start en Apache y MySQL. phpMyAdmin → Importar → `database/citas_db.sql`.
2. `.\mvnw spring-boot:run` y abrir [http://localhost:8080/](http://localhost:8080/)

## Ejecutar en Codespaces (perfil demo, H2 en memoria)

Code → Codespaces → crear sobre la rama. Arranca solo. Puerto 8080 en **Public**.

> El login compara contraseñas en texto plano solo para aprender (todos los usuarios de prueba: `Clave123`).
