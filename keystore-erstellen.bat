@echo off
rem Fire Shield - von FGSeRaser (https://github.com/FGSeRaser)
rem Erstellt EINMALIG deinen eigenen Signier-Schluessel. Damit lassen sich spaetere
rem Fire-Shield-Versionen einfach drueberinstallieren. fireshield.jks gut aufheben, NIE hochladen!
rem Braucht keytool (kommt mit Java / Android Studio).

if exist fireshield.jks (
  echo fireshield.jks gibt es schon - nichts zu tun.
  goto base64
)
keytool -genkeypair -v -keystore fireshield.jks -alias fireshield -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=FGSeRaser, O=FGSeRaser, C=DE"
if errorlevel 1 (
  echo keytool nicht gefunden. Java bzw. Android Studio installieren.
  pause
  exit /b 1
)

:base64
powershell -NoProfile -Command "[Convert]::ToBase64String([IO.File]::ReadAllBytes('fireshield.jks')) | Set-Content -NoNewline keystore_base64.txt"
echo.
echo Fertig. Jetzt auf GitHub im Repo FireShield unter
echo   Settings ^> Secrets and variables ^> Actions  diese 4 Secrets anlegen:
echo   KEYSTORE_BASE64        = Inhalt von keystore_base64.txt
echo   SIGNING_STORE_PASSWORD = dein Passwort von eben
echo   SIGNING_KEY_PASSWORD   = dein Passwort von eben
echo   SIGNING_KEY_ALIAS      = fireshield
echo.
echo Danach keystore_base64.txt loeschen.
pause
