# AutoClickerMVP

Autoclicker sencillo para Android con un punto de toque movible y un panel flotante para iniciar, ajustar el intervalo y detenerlo.

## Requisitos

- Android 7.0 (API 24) o posterior.
- Para compilar: JDK 17, Android SDK y Gradle 8.7.

## Compilar

```sh
gradle assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions compila cada push y publica el APK en **Releases**.

## Instalación y accesibilidad

Abre la app y pulsa **Abrir ajustes de accesibilidad**. Activa el servicio **Mi Auto Clicker**. Android necesita ese permiso para que la app muestre su panel y envíe los toques. Después, mueve el círculo rojo al lugar deseado y usa ▶ para iniciar. El botón − aumenta el intervalo y + lo reduce.

El servicio ejecuta gestos de toque y muestra controles flotantes; no necesita root.

## Colaborar

¡Las contribuciones son bienvenidas! Puedes abrir un issue con una idea o problema, o hacer un fork, crear una rama con tus cambios y enviar un Pull Request hacia `main`.
