# JALC - Calculadora Días Hábiles (ready for online build)

## Qué contiene
Proyecto Android (Kotlin + Jetpack Compose + Room) preparado para compilar en un entorno online como **Replit** o **Gitpod**.
Nombre de la app: **JALC**. Icono: calendario colorido (adaptive icon).

## Cómo compilar en Replit o Gitpod
1. Subir este repo o ZIP a Replit (create new Repl -> import from GitHub / upload files) o subir a GitHub y abrir con Gitpod.
2. En la terminal del entorno ejecutar:
   ```bash
   ./gradlew assembleDebug
   ```
3. El APK resultante estará en:
   `app/build/outputs/apk/debug/app-debug.apk`

## Notas
- Si el entorno online no incluye Gradle wrapper, ejecuta `gradle wrapper` primero o usa la UI de Replit que proporcione Gradle.
- Este proyecto es para pruebas (debug). Para release necesitarás configurar firma y ajustes adicionales.
