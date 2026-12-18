# Fire Shield

**Firewall pro App für Amazon-Fire-Tablets – ohne Root** · von [FGSeRaser](https://github.com/FGSeRaser)

Auf neuen Fire-OS-Versionen lässt Amazon seine Werbe- und Tracking-Apps nicht mehr abschalten. Fire Shield nimmt ihnen stattdessen das Internet weg: keine neue Werbung, kein Tracking, keine Fire-OS-Updates.

## So funktioniert's

Fire Shield startet ein lokales VPN, in das **nur die gesperrten Apps** geleitet werden. Deren Datenpakete werden einfach verworfen. Alle anderen Apps gehen ganz normal am VPN vorbei – kein Tempo-Verlust, kaum Akku, der Werbeblocker-DNS (Private DNS) bleibt für sie aktiv. Es werden keine Daten mitgelesen oder irgendwohin geschickt.

- Vorlagen: **Werbung & Tracking**, **Fire-OS-Updates**, **Alexa**
- Jede App einzeln sperren/freigeben (auch System-Apps)
- Startet nach Neustart und Update automatisch wieder
- Steuerbar per ADB – Fire Booster richtet alles mit einem Klick ein

## Einrichten mit Fire Booster (empfohlen)

Fire Booster › **Fire Shield** › „Installieren & einrichten". Fire Booster installiert die App, erteilt die VPN-Erlaubnis, wählt die Amazon-Apps aus und schaltet den Schutz ein.

## Steuerung per ADB

```
adb shell am broadcast -n de.fgseraser.fireshield/.CommandReceiver -a de.fgseraser.fireshield.COMMAND \
    --es preset ads --ez enable true
```

| Extra | Wirkung |
|---|---|
| `--es block a,b,c` | Liste der gesperrten Apps ersetzen |
| `--es add a,b` / `--es remove a` | Apps hinzufügen / entfernen |
| `--es preset ads\|updates\|alexa` | Vorlage hinzufügen |
| `--ez enable true\|false` | Schutz an / aus |

Ohne Extras wird nur der Status ausgegeben. Der Befehl ist durch `android.permission.DUMP` geschützt – nur die ADB-Shell darf ihn senden, keine andere App.

## Hinweise

- Es kann immer nur **eine** VPN-App aktiv sein.
- Gesperrte Apps zeigen bereits geladene Werbung evtl. noch, bis ihr Zwischenspeicher leer ist.

## Bauen

GitHub baut die APK automatisch: Tag pushen (`git tag v1.0.0 && git push --tags`) → Release mit `FireShield.apk`, ältere Releases werden gelöscht.

Damit spätere Versionen einfach drüber installiert werden können: einmal `keystore-erstellen.bat` ausführen und die 4 Secrets bei GitHub eintragen (steht im Fenster). Ohne Secrets wird mit einem Debug-Schlüssel signiert.

Lokal: Android Studio öffnen oder `gradle :app:assembleRelease` (Gradle 8.9, JDK 17).
