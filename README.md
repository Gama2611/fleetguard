# GAMA Flota (Android nativo · Kotlin + Jetpack Compose)

Control de mantenimiento, consumo y diagnóstico de vehículos (carros, camionetas, motos, camiones, gandolas), flotas de empresa y máquinas industriales.
ID de aplicación: `com.gamaingenieria.flota` (cámbialo en `app/build.gradle.kts` ANTES de subir a Play si quieres otro; luego no se puede cambiar).

## Funciones
- Activos con ficha técnica (combustible, motor, transmisión, aceite, neumáticos, VIN), flota/unidad/conductor y vencimientos de seguro, documentos e inspección.
- Plan de mantenimiento por km/horas y/o días con alertas (al día / próximo / vencido), plantillas sugeridas por tipo y "marcar como realizado".
- Combustible: tanqueadas, km/L, costo por km. Historial de fallas y partes.
- OBD-II (ELM327 Bluetooth): códigos de falla con descripción, borrado y datos en vivo. Máquinas/PLC por endpoint HTTP JSON.
- Mecánico virtual: Gemini, ChatGPT, Claude o DeepSeek (clave propia, guardada cifrada). La IA recibe ficha, plan, documentos, consumos y último diagnóstico.
- Onboarding y guía de usuario integrada. Datos locales (Room/SQLite).

## Compilar release firmado con GitHub Actions
Secretos requeridos (Settings → Secrets and variables → Actions): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Haz push a `main` (o crea un tag `v1.1.0`). El APK y el AAB firmados quedan en Actions → Artifacts → `FleetGuard-release`.
Usa Gradle 8.11.1, AGP 8.10.1, compileSdk/targetSdk 36 (requisito vigente de Google Play para apps nuevas).
**Si instalaste una versión anterior de prueba, desinstálala:** cambió la base de datos.

## Publicación
Ver `PUBLICAR-EN-GOOGLE-PLAY.md`. Gráficos de la ficha en `play-store-assets/`. Plantilla de política de privacidad en `POLITICA-DE-PRIVACIDAD.md`.

## Pendiente
- Cobro de suscripciones con Google Play Billing (la pantalla de Planes es informativa).
- Probar OBD-II con tu adaptador y vehículos reales.
