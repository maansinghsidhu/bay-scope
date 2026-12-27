# Política de Privacidad de BayScope

**Fecha de Vigencia:** Diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** maanindersinghsidhu@gmail.com  
**ID de Paquete:** `com.northfield.bayscope`

## 1. Diseño sin Conexión y Almacenamiento Local de Datos
BayScope opera sin conexión de forma predeterminada. La decodificación de códigos de falla SAE J2012, los cálculos de plausibilidad de fotogramas congelados y el atlas visual de desgaste del motor se ejecutan enteramente en su dispositivo sin transmitir entradas de diagnóstico a ningún servidor. Los perfiles de vehículos, sesiones de diagnóstico e inspecciones visuales se almacenan localmente utilizando Android Room y Jetpack DataStore.

## 2. Triaje Opcional de Motor por IA (Nivel Pro)
Cuando usted elige explícitamente capturar o seleccionar una imagen del compartimento del motor y toca **Ejecutar Triaje IA**, la foto seleccionada, el código OBD-II ingresado, el resumen del fotograma congelado y las notas de observación opcionales se envían a través de TLS a Firebase AI Logic (`gemini-2.5-flash`) únicamente para generar recomendaciones de inspección de diagnóstico. Los permisos de cámara y galería se solicitan solo cuando presiona Cámara o Galería, y las imágenes no se venden ni son utilizadas por BayScope para publicidad.

## 3. Sincronización Opcional de Taller Multidispositivo (Nivel Pro)
Iniciar sesión con Google (mediante Android Credential Manager) y habilitar la Sincronización en la Nube de Firestore es estrictamente opcional. Si decide iniciar sesión en el inquilino `bay-scope-22qfd` y activar la Sincronización Cloud, su dirección de correo, UID de usuario, perfiles de vehículos y sesiones de diagnóstico guardadas se almacenan en una base de datos Cloud Firestore aislada por inquilino (`bay-scope`) bajo la ruta de su cuenta autenticada para que pueda acceder a su registro de taller en varios dispositivos. Puede cerrar sesión en cualquier momento y seguir usando BayScope sin conexión.

## 4. Google Play Billing y Suscripciones
Las suscripciones Pro y actualizaciones de por vida (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) son procesadas exclusivamente por Google Play Billing. Northfield Software LTD nunca recopila ni almacena los detalles de su tarjeta de pago o cuenta bancaria.

## 5. Exportaciones, Respaldos y Eliminación de Datos
Las notas de taller en texto plano, registros CSV, informes PDF para mecánicos y respaldos JSON se crean en el dispositivo únicamente cuando usted inicia una exportación. Puede eliminar sesiones guardadas, inspecciones o datos locales de la aplicación en cualquier momento dentro de la app o mediante los ajustes del sistema Android, o solicitar la eliminación de registros sincronizados en la nube escribiendo a maanindersinghsidhu@gmail.com.

## 6. Privacidad de Menores y Actualizaciones de la Política
BayScope es una herramienta de taller automotriz no dirigida a menores de 13 años. Las actualizaciones de esta política se publican en `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.
