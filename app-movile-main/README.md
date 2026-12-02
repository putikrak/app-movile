# VITAIROS-M — App móvil de orientación y acompañamiento

## 1. Nombre del proyecto
**VITAIROS-M** (DSY1105 · Desarrollo de Aplicaciones Móviles · Duoc UC Sede Valparaíso / CITT)
Caso: VITAIROS SpA — experiencia móvil de orientación y acompañamiento.
> MVP académico. **No** es un producto clínico, no entrega diagnóstico ni reemplaza la atención profesional.
> Todos los datos (registros, profesionales, citas) son **ficticios o sintéticos**.

## 2. Integrantes
| Nombre | Responsabilidad principal |
|---|---|
| _Integrante 1 (completar)_ | App móvil, API externa, tests de la app |
| _Integrante 2 (completar)_ | Microservicios Spring Boot, APK firmado |

## 3. Funcionalidades
- **Onboarding** y pantalla principal con accesos rápidos.
- **Check-in emocional**: nivel de ánimo (1–5), categoría y nota opcional.
- **Bitácora** (CRUD completo contra `registros-service`): ver, crear, editar nota y eliminar registros.
- **Orientación**: chat guiado con "próximos pasos" y mensajes de seguridad.
- **Profesionales y citas** (CRUD contra `citas-service`): ver profesionales, agendar, cancelar y eliminar citas; el servidor evita horarios duplicados.
- **Recursos informativos**: consumo de API REST externa con Retrofit (con estados Cargando / Error / Reintentar).
- **Botón de emergencia** siempre visible, con alternativas de ayuda.
- Manejo de conectividad variable: si no hay servidor/Internet se muestra un mensaje y se puede reintentar.

**Arquitectura:** MVVM (`ui/screens` → `viewmodel` → `repository` → `data/remote`) con Kotlin, Jetpack Compose (Material 3), Retrofit, Gson y corrutinas.

```
app/                         App Android (Kotlin + Compose)
microservicios/
  registros-service/         Spring Boot · puerto 8081 · H2
  citas-service/             Spring Boot · puerto 8082 · H2
docs/TRELLO.md               Plan de tareas y evidencias
vitairos.jks + keystore.properties   Llave y configuración de firma (uso académico)
```

## 4. Endpoints utilizados

### API externa (Retrofit) — https://jsonplaceholder.typicode.com
| Método | Ruta | Uso |
|---|---|---|
| GET | `/posts` | Recursos informativos de prueba |

### Microservicio `registros-service` — `http://localhost:8081` (emulador: `http://10.0.2.2:8081`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/registros` | Lista el historial (más nuevo primero) |
| GET | `/api/registros/{id}` | Obtiene un registro |
| POST | `/api/registros` | Crea (valida nivel 1–5 y categoría) |
| PUT | `/api/registros/{id}` | Actualiza |
| DELETE | `/api/registros/{id}` | Elimina |

### Microservicio `citas-service` — `http://localhost:8082` (emulador: `http://10.0.2.2:8082`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/profesionales` | Lista profesionales ficticios (cargados al iniciar) |
| GET | `/api/profesionales/{id}` | Detalle |
| POST | `/api/profesionales` | Crea un profesional |
| GET | `/api/citas` | Lista citas |
| GET | `/api/citas/{id}` | Detalle |
| POST | `/api/citas` | Agenda (`409` si el horario ya fue tomado, `400` si no existe) |
| PUT | `/api/citas/{id}` | Cambia estado `AGENDADA` / `CANCELADA` |
| DELETE | `/api/citas/{id}` | Elimina |

Documentación Swagger: `http://localhost:8081/swagger-ui.html` y `http://localhost:8082/swagger-ui.html`.
Consola de la base H2: `http://localhost:8081/h2-console` (JDBC `jdbc:h2:file:./data/registrosdb`, usuario `sa`, sin clave) y `:8082` (`./data/citasdb`).

## 5. Pasos para ejecutar

**Requisitos:** Android Studio actualizado, JDK 17+, Maven (o IntelliJ).

1. **Microservicios** (dos terminales):
   ```bash
   cd microservicios/registros-service && mvn spring-boot:run
   cd microservicios/citas-service     && mvn spring-boot:run
   ```
2. **App:** abre la carpeta raíz en Android Studio → *Sync* → crea un emulador en *Device Manager* → *Run ▶*.
   El emulador llega al PC por `10.0.2.2`. En un celular físico cambia `BACKEND_HOST` en `RetrofitInstance.kt` por la IP de tu PC y agrégala en `res/xml/network_security_config.xml`.
3. **Tests de la app:** `./gradlew testDebugUnitTest` (lógica) · `./gradlew connectedDebugAndroidTest` (UI, con emulador).
4. **Cobertura (JaCoCo):** `./gradlew createDebugUnitTestCoverageReport` → reporte HTML en `app/build/reports/coverage/test/debug/`.
5. **Tests de los microservicios:** `mvn test` dentro de cada carpeta.
6. **APK firmado:** `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`
   (o *Build → Generate Signed App Bundle / APK → APK*, usando `vitairos.jks`).
   Verifica la firma: `apksigner verify --verbose app-release.apk`.

## 6. Captura del APK firmado y .jks
- Llave: `vitairos.jks` (alias `vitairos`) y configuración en `keystore.properties` + bloque `signingConfigs` de `app/build.gradle.kts`.
- Agrega aquí tus capturas: `docs/apk-firmado.png` y `docs/keytool-list.png` (salida de `keytool -list -keystore vitairos.jks`).
- APK firmado entregado: `apk/app-release.apk`.

> ⚠️ El `.jks` y sus claves se incluyen en el repositorio **solo porque la pauta académica lo exige**. En un proyecto real nunca se versionan.
