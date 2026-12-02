# VITAIROS-M — App móvil de orientación y acompañamiento

## 1. Nombre del proyecto
**VITAIROS-M**  
Asignatura: Desarrollo de Aplicaciones Móviles (DSY1105) — Duoc UC Sede Valparaíso.  
*Nota: Proyecto académico con datos simulados. No corresponde a una herramienta médica ni entrega diagnósticos reales.*

## 2. Integrantes
* **Christian Hernandez V.** — Desarrollo de interfaz en Jetpack Compose, consumo de API externa con Retrofit, pruebas unitarias y generación de APK firmado.
* **Wladimir Fernandez** — Desarrollo de microservicios en Spring Boot (`registros-service` y `citas-service`), conexión con base de datos y configuración de firma digital.

## 3. Funcionalidades
La aplicación sigue el patrón de arquitectura **MVVM** (`ui/screens` → `viewmodel` → `repository` → `data/remote`) usando Kotlin y Jetpack Compose:
* **Inicio y Onboarding:** Pantalla de bienvenida y menú con accesos directos a las secciones principales.
* **Check-in emocional:** Permite registrar cómo se siente el usuario en una escala del 1 al 5, elegir una categoría y escribir una nota opcional.
* **Bitácora (CRUD completo):** Conectada al microservicio `registros-service` para listar, crear, editar notas y eliminar registros emocionales.
* **Orientación:** Flujo guiado con recomendaciones y pasos a seguir.
* **Profesionales y Citas (CRUD completo):** Conectado al microservicio `citas-service` para ver profesionales disponibles, agendar horas (validando que no se repita el horario), cancelar y eliminar citas.
* **Recursos informativos:** Sección que consume una API REST externa mediante Retrofit, manejando estados de carga, error y botón de reintentar.
* **Botón de emergencia:** Acceso rápido visible desde la app con números y alternativas de ayuda.

### Estructura del proyecto
* `app/` — Código fuente de la aplicación Android (Kotlin + Jetpack Compose).
* `microservicios/registros-service/` — Microservicio Spring Boot (puerto `8081`, base de datos H2).
* `microservicios/citas-service/` — Microservicio Spring Boot (puerto `8082`, base de datos H2).
* `apk/app-release.apk` — Ejecutable final firmado digitalmente.
* `docs/TRELLO.md` — Evidencia y planificación de tareas en Trello.
* `vitairos.jks` y `keystore.properties` — Llave y credenciales de firma generadas para la evaluación.

## 4. Endpoints utilizados

### API Externa (Retrofit)
Base URL: `https://jsonplaceholder.typicode.com`
* `GET /posts` — Obtiene el listado de recursos informativos mostrados en la sección de Recursos.

### Microservicio `registros-service`
Base URL local: `http://localhost:8081` (desde el emulador Android: `http://10.0.2.2:8081`)
* `GET /api/registros` — Lista todos los registros emocionales guardados.
* `GET /api/registros/{id}` — Consulta un registro específico por su ID.
* `POST /api/registros` — Guarda un nuevo check-in emocional.
* `PUT /api/registros/{id}` — Actualiza la información de un registro existente.
* `DELETE /api/registros/{id}` — Elimina un registro de la base de datos.

### Microservicio `citas-service`
Base URL local: `http://localhost:8082` (desde el emulador Android: `http://10.0.2.2:8082`)
* `GET /api/profesionales` — Lista los profesionales disponibles.
* `GET /api/profesionales/{id}` — Muestra el detalle de un profesional.
* `POST /api/profesionales` — Registra un nuevo profesional.
* `GET /api/citas` — Lista todas las citas agendadas.
* `GET /api/citas/{id}` — Obtiene el detalle de una cita.
* `POST /api/citas` — Agenda una nueva cita (devuelve error `409` si el horario ya está ocupado).
* `PUT /api/citas/{id}` — Actualiza el estado de la cita (`AGENDADA` / `CANCELADA`).
* `DELETE /api/citas/{id}` — Elimina una cita.

## 5. Pasos para ejecutar

**Requisitos previos:** Tener instalado Android Studio, IntelliJ IDEA (o Maven) y JDK 17.

1. **Levantar los microservicios (Backend):**
   * Abrir las carpetas `microservicios/registros-service` y `microservicios/citas-service` en IntelliJ IDEA.
   * Ejecutar `RegistrosServiceApplication.java` (iniciará en el puerto `8081`) y `CitasServiceApplication.java` (iniciará en el puerto `8082`).
   * *Alternativa por consola:* ejecutar `mvn spring-boot:run` dentro de cada carpeta.
2. **Ejecutar la aplicación móvil:**
   * Abrir la carpeta raíz del proyecto en Android Studio y esperar a que termine la sincronización de Gradle.
   * Iniciar un emulador desde el *Device Manager* (el emulador se conecta a los microservicios locales mediante `10.0.2.2`).
   * Presionar el botón **Run ▶**.
3. **Ejecutar las pruebas unitarias:**
   * En Android Studio: hacer clic derecho sobre `app/src/test` y seleccionar **Run 'Tests'** (o ejecutar `./gradlew testDebugUnitTest` en la terminal).
   * En los microservicios: ejecutar `mvn test` dentro de cada carpeta de servicio.

## 6. Captura del APK firmado y .jks
El archivo instalador fue generado y firmado utilizando el almacén de llaves `vitairos.jks` (alias `vitairos`) configurado en `keystore.properties` y `app/build.gradle.kts`.

* **Archivo APK generado:** `apk/app-release.apk`
* **Certificado utilizado:** `vitairos.jks`

![Evidencia APK firmado y archivo .jks](docs/captura-apk.png)