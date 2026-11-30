# Plan de Trello — VITAIROS-M (Evaluación Parcial 4)

Crea un tablero **VITAIROS-M DSY1105** con las listas **Por hacer / En curso / Finalizado**.
Asigna cada tarjeta a UN integrante (la pauta exige tareas distribuidas) y sube capturas.

| # | Tarjeta | Responsable | Lista final | Evidencia (captura) |
|---|---|---|---|---|
| 1 | Crear repo GitHub público + agregar docente | Integrante 1 | Finalizado | Pantalla de colaboradores |
| 2 | Estructura MVVM + navegación corregida | Integrante 1 | Finalizado | Árbol de carpetas |
| 3 | API externa con Retrofit (Recursos) | Integrante 1 | Finalizado | Pantalla Recursos |
| 4 | Microservicio registros-service (CRUD + H2) | Integrante 2 | Finalizado | Swagger `/swagger-ui.html` :8081 |
| 5 | Microservicio citas-service (CRUD + H2) | Integrante 2 | Finalizado | Swagger :8082 |
| 6 | Integrar Bitácora (CRUD) con registros-service | Integrante 1 | Finalizado | Crear/editar/eliminar en la app |
| 7 | Integrar Profesionales y citas con citas-service | Integrante 2 | Finalizado | Agendar/cancelar en la app |
| 8 | Tests unitarios app (Kotest + MockK) | Integrante 1 | Finalizado | Consola de tests en verde |
| 9 | Tests unitarios microservicios (JUnit 5 + Mockito) | Integrante 2 | Finalizado | `mvn test` en verde |
| 10 | Reporte de cobertura ≥ 80% | Integrante 1 | Finalizado | Reporte JaCoCo |
| 11 | Generar APK firmado + .jks | Integrante 2 | Finalizado | APK + `keytool -list` |
| 12 | README.md completo | Ambos | Finalizado | README en GitHub |

## Commits sugeridos (mensajes técnicos, uno por integrante como mínimo)
- `feat(app): consumo de API externa con Retrofit y MVVM`
- `fix(nav): corrige rutas orientacion/profesionales`
- `feat(registros-service): CRUD de registros emocionales con H2`
- `feat(citas-service): profesionales y CRUD de citas`
- `feat(app): integra bitácora con registros-service`
- `feat(app): integra agenda con citas-service`
- `test(app): pruebas de ViewModel y repositorios`
- `test(microservicios): pruebas de servicios con Mockito`
- `build: firma de APK release con keystore`
- `docs: README y evidencias`
