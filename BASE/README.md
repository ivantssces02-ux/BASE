# BASE — Proyecto integrador

BASE ayuda a trabajadores independientes a estimar su costo por hora, elaborar cotizaciones, registrar clientes y proyectos, y controlar actividades, pagos, modificaciones y saldos en MXN.

## Estructura

- `android/`: prototipo Android en Kotlin, Jetpack Compose y Gradle. Identificador `com.ct.base`, versión 1.0, Android 7.0 (API 24) o superior.
- `ios/`: adaptación iOS con UIKit, WKWebView y recursos web locales. Identificador original `com.ct.base`, versión 2.0, iOS/iPadOS 16 o superior.
- `.github/workflows/ipa.yml`: compilación opcional de la IPA en un runner macOS de GitHub Actions.

## Ejecutar en Android

1. Instala Android Studio, JDK 17 y Android SDK 35.
2. Abre la carpeta `android/` como proyecto y sincroniza Gradle.
3. Selecciona un emulador o teléfono Android con API 24 o superior.
4. Pulsa **Run**. Alternativamente, en Windows ejecuta `gradlew.bat assembleDebug` desde `android/` y localiza la APK en `app/build/outputs/apk/debug/`.

## Ejecutar en iOS desde Windows

1. Obtén la IPA de BASE v2 (la entrega compilada o el artefacto de GitHub Actions).
2. Instala [Sideloadly](https://sideloadly.io/) y sus dependencias requeridas en Windows. Conecta el iPhone/iPad compatible.
3. Selecciona el dispositivo, carga la IPA y firma con tu propia cuenta Apple.
4. Confía en el certificado de tu desarrollador en Configuración si se solicita, activa el Modo de desarrollador si corresponde y abre BASE.

La IPA entregada necesita ser firmada con la cuenta de instalación. No incluye contraseñas, certificados de desarrollo ni perfiles de aprovisionamiento. Con una cuenta gratuita normalmente se requiere renovación periódica de la firma.

### Compilar mediante GitHub Actions

Sube **todo el contenido** de esta carpeta a la raíz del repositorio, incluidas `.github/` y `.gitignore`. En GitHub, abre **Actions → Build BASE iOS IPA → Run workflow**. Descarga el artefacto `BASE-v2-iOS`, extrae la IPA y fírmala con Sideloadly. El workflow está configurado pero no ha sido ejecutado en el repositorio de GitHub pendiente de publicación.

También puedes consultar `ios/README.md` para compilación mediante LLVM y más instrucciones sobre Sideloadly.

## Pruebas

Desde la raíz:

```sh
node ios/Tests/formulas.test.js
CHROMIUM=/ruta/chromium node ios/Tests/ui.test.js
python3 ios/Build/verify-ipa.py /ruta/BASE_v2_iOS.ipa
```

La prueba de UI requiere Playwright y Chromium. La primera prueba requiere Node.js y no tiene dependencias externas. Se verificaron fórmulas, flujo de interfaz y persistencia web; la estructura de la IPA fue validada y el alumno confirmó que abrió en un iPhone mediante Sideloadly. La cobertura completa en dispositivo físico y Android sigue pendiente.

## Datos y seguridad

Sin API, servidor, registro de usuarios ni sesión propia. Android mantiene los datos en memoria. iOS guarda el estado local por NSUserDefaults y usa localStorage cuando está disponible. Los datos iniciales son ejemplos incluidos en el código. No subas datos de clientes reales, credenciales, llaves ni archivos de firma al repositorio.
