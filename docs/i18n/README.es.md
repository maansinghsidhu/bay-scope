# BayScope (`bay-scope`)

Decodifique fallas OBD-II e inspeccione bujías, correas y fugas de motor lado a lado.

## Resumen
BayScope es una consola de comandos de diagnóstico automotriz avanzada que funciona sin conexión, diseñada para mecánicos aficionados y profesionales de talleres. Combina un robusto decodificador fuera de línea de códigos de falla P/B/C/U SAE J2012 con cálculos de plausibilidad de fotogramas congelados y un atlas interactivo de desgaste del compartimento del motor.

## Características Principales
- **Decodificador SAE J2012 sin conexión**: Búsqueda instantánea de códigos de falla P/B/C/U con puntuación de gravedad y ranking de probabilidad de causa raíz sin requerir conexión activa a internet.
- **Calculadora de Plausibilidad de Fotograma Congelado**: Evalúa los ajustes de combustible STFT/LTFT, pendientes de calentamiento del refrigerante y voltajes de carga para detectar fugas de vacío ocultas o termostatos defectuosos.
- **Atlas Interactivo del Motor**: Guía visual comparativa para depósitos en aislantes de bujías, agrietamiento de correas serpentinas e identificación de fugas de fluidos de colores.
- **Registro de Sesiones y Diagnóstico**: Registre sesiones de diagnóstico y exporte notas de taller limpias en texto plano o CSV.
- **Triaje Profesional Gemini 2.5 Flash (Nivel Pro)**: Análisis multimodal de fotos del compartimento del motor con IA que correlaciona códigos de falla con el estado de bujías y fluidos.
- **Sincronización Multidispositivo de Taller**: Respaldo seguro de flota vehicular mediante Firebase Auth (Google Sign-In) y Cloud Firestore.
- **Informes Profesionales para Mecánicos**: Genere reportes en PDF completos que combinan telemetría OBD en vivo con fotos anotadas de inspección del motor.

## Arquitectura y Tecnología
- **Interfaz**: Jetpack Compose, Material 3, tipografía Barlow Condensed y JetBrains Mono, soporte de borde a borde (edge-to-edge).
- **Arquitectura**: MVVM limpio, Coroutines y Flow de Kotlin, base de datos local Room, preferencias DataStore.
- **Doble Variante**: `foss` (100% de código abierto, cero rastreadores/binarios propietarios) y `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Política de Privacidad
[Política de Privacidad de BayScope](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Instrucciones de Compilación
```bash
# Ensamblar APK de depuración FOSS
./gradlew :app:assembleFossDebug

# Ejecutar pruebas unitarias e instrumentadas
./gradlew :app:testFossDebugUnitTest
```

## Licencia
Apache-2.0 © 2026 Northfield Software LTD.
