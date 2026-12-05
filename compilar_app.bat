@echo off
echo [1/3] Configurando entorno Java...
set JAVA_HOME=D:\AndroidToolchain\jdk
set PATH=%JAVA_HOME%\bin;%PATH%

echo [2/3] Compilando la aplicacion...
call gradlew.bat assembleDebug

echo [3/3] Copiando APK a la raiz...
copy /y "app\build\outputs\apk\debug\app-debug.apk" "FitCasa-debug.apk"

echo.
echo ==========================================
echo ¡LISTO! El APK esta en la raiz: FitCasa-debug.apk
echo ==========================================
pause