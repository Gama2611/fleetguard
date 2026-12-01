# Cómo publicar GAMA Flota en Google Play

> Nadie (ni yo) debe recibir tu contraseña de Google. La cuenta de desarrollador la creas y manejas tú.

## 1. Cuenta de desarrollador
1. Entra a https://play.google.com/console/signup con la cuenta de Google que quieras como dueña.
2. Elige **Personal** u **Organización**. Pago único de 25 USD. Venezuela figura como país válido para registro de desarrollador y de comerciante en la tabla oficial de Google.
3. Verifica tu identidad (documento y datos). Las organizaciones además piden número D-U-N-S.
4. Para vender suscripciones: crea el **perfil de pagos** (Configuración → Perfil de pagos). La cuenta bancaria debe estar en el mismo país del perfil.

## 2. Regla de prueba para cuentas personales nuevas
Si tu cuenta personal es posterior al 13/11/2023, antes de pasar a Producción debes tener una **prueba cerrada con mínimo 12 testers inscritos de forma continua durante 14 días** y luego solicitar acceso a producción. Una cuenta de **organización** no tiene esta exigencia. Planifica unas 3 semanas para el primer lanzamiento.

## 3. Crear la app
1. Play Console → Crear app → nombre "GAMA Flota", idioma Español, tipo App, gratuita (las suscripciones se configuran después).
2. ID de paquete: `com.gamaingenieria.flota`. Si Play indica que ya existe, cámbialo en `app/build.gradle.kts` (applicationId) antes de la primera subida.
3. Activa **Play App Signing**. Sube el `.aab` firmado que genera GitHub Actions (tu keystore actúa como clave de subida).

## 4. Ficha de la tienda
- Ícono 512×512 y gráfico destacado 1024×500: carpeta `play-store-assets/`.
- Mínimo 2 capturas de pantalla (toma capturas de la app ya instalada).
- Descripción corta (≤80) y larga. Categoría sugerida: Auto y vehículos.
- **URL de política de privacidad** (obligatoria): publica `POLITICA-DE-PRIVACIDAD.md` en una página web tuya.
- Formulario de **Seguridad de los datos**: la app guarda datos en el dispositivo; cuando el usuario consulta la IA, envía el contexto del activo al proveedor que él eligió con su propia clave. No uses cifras que no apliquen: revisa cada pregunta con calma.
- Clasificación de contenido, público objetivo (adultos) y declaración de permisos (Bluetooth para el adaptador OBD-II).

## 5. Requisitos técnicos ya cubiertos
- targetSdk 36 (Google exige API 36 para apps nuevas desde el 31/08/2026).
- Formato AAB firmado.

## 6. Pendiente de tu lado
- Suscripciones: hay que integrar Google Play Billing y crear los productos en Play Console.
- Verifica que el nombre "GAMA Flota" no choque con otra app o marca: búscalo en Google Play, en el SAPI (marcas en Venezuela) y, si vas a vender fuera, en USPTO/EUIPO. Alternativas listas para cambiar en `strings.xml`: "GAMA Taller", "GAMA Fleet".
