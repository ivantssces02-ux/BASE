# BASE v2 — edición iOS para Sideloadly

Port de la aplicación Android BASE v2 (Kotlin/Jetpack Compose) a una aplicación iOS que usa un contenedor nativo UIKit/WebKit y recursos locales HTML, CSS y JavaScript. No necesita un servidor ni conexión a Internet para realizar cálculos y registrar datos.

## Instalación en Windows

1. Descarga Sideloadly desde https://sideloadly.io/ e instala sus dependencias para Windows (Apple iTunes e iCloud de la web, no las ediciones Microsoft Store, según el sitio oficial).
2. Conecta un iPhone o iPad con iOS/iPadOS 16 o posterior al PC y acepta confiar en el ordenador.
3. Abre Sideloadly. Selecciona el dispositivo, arrastra **BASE_v2_iOS.ipa** e introduce tu propia cuenta de Apple. Usa la configuración de firma normal (sin ajustes, inyecciones ni jailbreak).
4. Pulsa Start y completa la verificación de Apple si aparece.
5. En el dispositivo activa, si es necesario, Ajustes > Privacidad y seguridad > Modo de desarrollador, reinicia y confirma. Si se solicita confiar en el desarrollador, ve a Ajustes > General > VPN y gestión de dispositivos y confía en tu certificado.
6. Abre BASE. Una cuenta gratuita requiere renovar la firma cada siete días; puedes activar el refresco automático de Sideloadly. Conserva el mismo Apple ID y bundle ID entre actualizaciones para mantener los datos locales.

La IPA tiene una firma ad hoc provisional del ejecutable: **Sideloadly debe volver a firmarla** con tu cuenta y generar el perfil de aprovisionamiento. No incluye certificados, contraseñas ni credenciales.

## Contenido

- Inicio, saldo y número de clientes/cotizaciones.
- Calculadora de costos por hora con equipo, servicios, sueldo, horas y margen.
- Cotizaciones con conceptos, horas, indirectos, imprevistos, ganancia, descuento y vistas interna/cliente.
- Clientes, proyectos, actividades ponderadas, pagos, modificaciones y saldos.
- Marca, icono, tipografía Sora y colores del proyecto original.
- Conserva los dos clientes de ejemplo que estaban definidos en código en la app Android. No importa datos de una instalación física Android.
- Persistencia local añadida: los cambios y borrador de cotización se guardan en el dispositivo a través de NSUserDefaults, con respaldo en almacenamiento web cuando es posible. No hay sincronización en la nube. Desinstalar la aplicación puede borrar esos datos.

## Compilar de nuevo

### Sin Mac propia: GitHub Actions

En la raíz del repositorio se incluye `.github/workflows/ipa.yml`. Si quieres una compilación usando las herramientas oficiales de Apple, crea un repositorio privado de GitHub desde Windows, sube el **contenido de la carpeta raíz BASE** (incluida la carpeta oculta `.github`), abre Actions > Build BASE iOS IPA > Run workflow. El runner macOS compila con el SDK oficial de iPhoneOS y publica la IPA como artefacto. Descárgalo, descomprímelo y arrastra el archivo IPA a Sideloadly. Su disponibilidad y cuotas dependen de GitHub. No requiere certificados o secretos Apple en GitHub.

### Linux / WSL con LLVM (opcional)

Se requiere clang y ld64.lld compatibles (probado con LLVM 19), Python 3 y zip. Ejecuta:

    bash build.sh dist

El script crea `dist/BASE_v2_iOS.ipa`. Si las herramientas tienen nombres versionados, especifica `CLANG=clang-19 LD64_LLD=ld64.lld-19 bash build.sh dist`. El enlace usa declaraciones mínimas de API pública y librerías presentes en iOS; no contiene binarios de Apple.

### Verificaciones

    node Tests/formulas.test.js
    python3 Build/verify-ipa.py dist/BASE_v2_iOS.ipa

Para las pruebas de interacción se requiere Node, Playwright y un ejecutable Chromium: `CHROMIUM=/ruta/chromium node Tests/ui.test.js`.

En la entrega se probaron las fórmulas y las interacciones con navegador Chromium móvil; también se comprobó la estructura ZIP, Info.plist, ejecutable ARM64 Mach-O para dispositivo iOS, firma provisional y recursos. No se cuenta con iPhone/iPad físico ni con Sideloadly para ensayar la instalación, firma o comportamiento específico de WebKit/iOS. La IPA debe tratarse como primera compilación de prueba; si el dispositivo rechaza la instalación o no abre, comparte el mensaje de error exacto, versión de iOS y modelo.

Fuentes de instalación:
- https://sideloadly.io/
- https://sideloadly.io/faq.html
- https://developer.apple.com/documentation/xcode/enabling-developer-mode-on-a-device/
