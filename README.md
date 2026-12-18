<div align="center">

<img src="docs/banner.png" alt="Fire Shield – Firewall pro App für Amazon-Fire-Tablets" width="100%">

<br>

[![Version](https://img.shields.io/github/v/release/FGSeRaser/Fire-Shield?style=for-the-badge&color=ff8c1a&labelColor=1c1d22&label=Version)](https://github.com/FGSeRaser/Fire-Shield/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/FGSeRaser/Fire-Shield/total?style=for-the-badge&color=ff8c1a&labelColor=1c1d22&label=Downloads)](https://github.com/FGSeRaser/Fire-Shield/releases)
[![Android](https://img.shields.io/badge/Android-5.1%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=1c1d22)](#-installieren)
[![Fire OS](https://img.shields.io/badge/Fire%20OS-5%20bis%208.3-FF9900?style=for-the-badge&logo=amazon&logoColor=white&labelColor=1c1d22)](#-warum-fire-shield)
[![Root](https://img.shields.io/badge/Root-nicht%20nötig-50cd7d?style=for-the-badge&labelColor=1c1d22)](#-datenschutz)

### Amazon lässt seine Werbe-Apps nicht mehr abschalten?<br>Dann nimm ihnen einfach das Internet weg.

**[⬇️ APK laden](https://github.com/FGSeRaser/Fire-Shield/releases/latest/download/FireShield.apk)** &nbsp;·&nbsp;
**[⚙️ So funktioniert's](#️-so-funktionierts)** &nbsp;·&nbsp;
**[📲 Installieren](#-installieren)** &nbsp;·&nbsp;
**[❓ FAQ](#-faq)**

</div>

---

<table>
<tr>
<td width="45%" align="center">
<img src="docs/phone.png" alt="Fire Shield auf dem Tablet" width="100%">
<br><sub>Vorschau der App</sub>
</td>
<td width="55%" valign="middle">

## 💡 Was ist Fire Shield?

Eine kleine, schnelle **Firewall pro App** für Amazon-Fire-Tablets. Du hakst an, welche Apps kein Internet mehr bekommen sollen – fertig.

- 🛑 **Keine neue Werbung** auf dem Sperrbildschirm und im Startbildschirm
- 🕵️ **Kein Tracking** – Amazons Metrik-Dienste kommen nicht mehr raus
- 🔄 **Keine ungewollten Updates**, die Werbung zurückbringen
- ⚡ **Kein Tempo-Verlust** – alle anderen Apps laufen ganz normal
- 🔁 **Startet automatisch** nach jedem Neustart
- 🪶 **Winzig** – ohne Zusatzbibliotheken, gemacht für schwache Tablets

</td>
</tr>
</table>

---

## 🤔 Warum Fire Shield?

Auf neueren Fire-OS-Versionen (z. B. **8.3.x**) sperrt Amazon das Abschalten seiner eigenen Apps. Tools wie Fire Toolbox oder ADB-Befehle melden dann nur noch *„Exception occurred while executing 'disable-user'“*.

Fire Shield geht einen anderen Weg: Die Apps dürfen weiterlaufen – **aber sie erreichen das Internet nicht mehr**. Ohne Internet keine neue Werbung, kein Tracking, keine Updates.

---

## ⚙️ So funktioniert's

Fire Shield startet ein **lokales VPN direkt auf dem Tablet** – ohne Server, ohne Konto. Android schickt **nur die gesperrten Apps** in dieses VPN, und dort werden ihre Datenpakete einfach verworfen. Alle anderen Apps gehen ganz normal am VPN vorbei.

```mermaid
flowchart LR
    subgraph T["📱 Fire-Tablet"]
        A1["🛑 Sperrbildschirm-Werbung"]
        A2["🛑 Amazon-Metriken"]
        A3["🛑 Fire-OS-Update"]
        B1["✅ YouTube, Spiele, Browser …"]
        V(["🔥 Fire Shield<br/>lokales VPN"])
    end
    A1 --> V
    A2 --> V
    A3 --> V
    V --> X["🗑️ verworfen"]
    B1 --> I["🌐 Internet"]
    classDef bad fill:#3a2a14,stroke:#ff8c1a,color:#eaeaf0
    classDef good fill:#1f3a2a,stroke:#50cd7d,color:#eaeaf0
    classDef shield fill:#ff8c1a,stroke:#ff8c1a,color:#16171c
    class A1,A2,A3,X bad
    class B1,I good
    class V shield
```

> [!TIP]
> Weil nur die gesperrten Apps durchs VPN laufen, bleibt dein **Werbeblocker-DNS** (Private DNS, z. B. AdGuard) für alle anderen Apps aktiv. Beides zusammen ist die stärkste Kombi.

---

## 📲 Installieren

### ⭐ Am einfachsten: mit Fire Booster

Mit **[Fire Booster](https://github.com/FGSeRaser/FireBooster)** am PC ist alles ein Klick:

1. Tablet per USB verbinden
2. Bereich **Fire Shield** öffnen
3. **„Installieren & einrichten“** klicken

Fire Booster lädt die neueste APK, installiert sie, **erteilt die VPN-Erlaubnis** (keine Nachfrage am Tablet), nimmt Fire Shield aus dem Akku-Sparen, richtet den **Autostart nach Neustart** ein, wählt die Amazon-Apps aus und schaltet den Schutz ein.

<details>
<summary><b>📱 Ohne PC – direkt am Tablet</b></summary>
<br>

1. **[FireShield.apk](https://github.com/FGSeRaser/Fire-Shield/releases/latest/download/FireShield.apk)** im Silk-Browser herunterladen
2. Öffnen und Installation erlauben (*Apps aus unbekannten Quellen*)
3. Fire Shield starten, **„+ Werbung & Tracking“** antippen
4. **„Schutz einschalten“** und die VPN-Anfrage mit **OK** bestätigen

Fertig – oben in der Statusleiste erscheint ein kleiner Schlüssel. Das zeigt, dass der Schutz läuft.

</details>

---

## 🎛️ Bedienung

| Knopf | Was passiert |
|---|---|
| **+ Werbung & Tracking** | Sperrbildschirm-Werbung, Spotlight, Angebote, On Deck, Werbe-ID, alle Amazon-Metriken |
| **+ Updates** | Fire-OS-Updates (so macht es auch die Fire Toolbox) |
| **+ Alexa** | Alexa und Alexa-Kommunikation |
| **App antippen** | Einzelne App sperren oder freigeben – auch System-Apps |
| **Schutz ein/aus** | Startet oder stoppt die Firewall |

Gesperrte Apps stehen immer oben in der Liste und sind orange markiert. Der Zähler zeigt, wie viele Verbindungsversuche schon abgefangen wurden.

---

## 🔒 Datenschutz

- **Kein Server, kein Konto, keine Werbung** in Fire Shield selbst
- Datenpakete der gesperrten Apps werden **nur verworfen** – nicht gelesen, nicht gespeichert, nicht weitergeleitet
- Alle anderen Apps laufen **gar nicht** durch Fire Shield
- Der komplette Quellcode liegt hier im Repo

---

## 🧑‍💻 Steuerung per ADB

Fire Shield lässt sich per ADB fernsteuern – so richtet Fire Booster es ein. Der Befehl ist durch `android.permission.DUMP` geschützt: **Nur die ADB-Shell darf ihn senden, keine andere App.**

```bash
adb shell am broadcast -n de.fgseraser.fireshield/.CommandReceiver \
    -a de.fgseraser.fireshield.COMMAND --es preset ads --ez enable true
```

| Extra | Wirkung |
|---|---|
| `--es block a,b,c` | Liste der gesperrten Apps ersetzen |
| `--es add a,b` | Apps hinzufügen |
| `--es remove a` | Apps freigeben |
| `--es preset ads\|updates\|alexa` | Vorlage hinzufügen |
| `--ez enable true\|false` | Schutz an / aus |
| *(ohne Extras)* | Nur Status ausgeben |

VPN-Erlaubnis ohne Nachfrage erteilen:

```bash
adb shell appops set de.fgseraser.fireshield ACTIVATE_VPN allow
```

---

## ❓ FAQ

<details>
<summary><b>🔑 Was ist das Schlüssel-Symbol oben?</b></summary>
<br>

Android zeigt bei jeder VPN-App einen Schlüssel an. Er bedeutet nur: Fire Shield ist aktiv. Deine Daten gehen nirgendwohin.

</details>

<details>
<summary><b>📺 Ich sehe trotzdem noch Werbung</b></summary>
<br>

Werbung, die schon vorher auf dem Tablet gespeichert wurde, kann noch eine Weile auftauchen – **neue kommt nicht mehr nach**. Ein Neustart des Tablets hilft oft sofort. Für Werbung in Apps und Spielen zusätzlich den Werbeblocker-DNS in Fire Booster einschalten.

</details>

<details>
<summary><b>🔌 Ich nutze schon eine andere VPN-App</b></summary>
<br>

Android erlaubt immer nur **ein** VPN gleichzeitig. Startest du eine andere VPN-App, pausiert Fire Shield und zeigt das in der App an.

</details>

<details>
<summary><b>🔋 Frisst das Akku?</b></summary>
<br>

Kaum. Fire Shield verarbeitet nur die Pakete der gesperrten Apps – und davon kommen immer weniger, weil diese Apps ohne Internet aufgeben. Normale Apps laufen gar nicht durch Fire Shield.

</details>

<details>
<summary><b>❌ „Keine gesperrte App auf diesem Tablet gefunden“</b></summary>
<br>

Fire Shield startet absichtlich nicht, wenn keine ausgewählte App auf dem Tablet ist – sonst hätte das ganze Tablet kein Internet mehr. Einfach eine Vorlage antippen oder Apps aus der Liste wählen.

</details>

---

## 🛠️ Selbst bauen

<details>
<summary><b>Für Entwickler</b></summary>
<br>

Reines Java, **ohne AndroidX** – dadurch winzig und schnell. `minSdk 22` (Fire OS 5+), `targetSdk 33`.

| Datei | Inhalt |
|---|---|
| `ShieldVpnService.java` | Das „Schwarze-Loch“-VPN, nur für gesperrte Apps |
| `MainActivity.java` | Oberfläche ohne XML-Layouts |
| `CommandReceiver.java` | ADB-Steuerung (nur Shell) |
| `BootReceiver.java` | Autostart nach Neustart/Update |
| `Presets.java` | Vorlagen: Werbung, Updates, Alexa |

**Lokal:** Android Studio öffnen oder `gradle :app:assembleRelease` (Gradle 8.9, JDK 17).

**Automatisch:** Ein Release mit neuem Tag (z. B. `v1.0.1`) auf GitHub anlegen – die Action baut `FireShield.apk`, hängt sie an und löscht ältere Releases.

**Eigener Signier-Schlüssel** (damit Updates sich drüber installieren lassen): einmal einen Schlüssel erstellen und als Base64 speichern

```bat
keytool -genkeypair -v -keystore fireshield.jks -alias fireshield -keyalg RSA -keysize 2048 -validity 10000
powershell -c "[Convert]::ToBase64String([IO.File]::ReadAllBytes('fireshield.jks')) | Set-Content -NoNewline keystore_base64.txt"
```

und unter *Settings › Secrets and variables › Actions* diese Secrets anlegen (`fireshield.jks` gut aufheben, nie hochladen):

| Secret | Inhalt |
|---|---|
| `KEYSTORE_BASE64` | Inhalt von `keystore_base64.txt` |
| `SIGNING_STORE_PASSWORD` | dein Keystore-Passwort |
| `SIGNING_KEY_PASSWORD` | dein Key-Passwort |
| `SIGNING_KEY_ALIAS` | `fireshield` |

</details>

---

## 💛 Autor

<table>
<tr>
<td><img src="docs/icon.png" width="72" alt="Fire Shield Icon"></td>
<td>

**Fire Shield** wird entwickelt von **[FGSeRaser](https://github.com/FGSeRaser)**.<br>
Am besten zusammen mit **[Fire Booster](https://github.com/FGSeRaser/FireBooster)** – Debloat, Werbeblocker und Speed-Boost für Fire-Tablets.

</td>
</tr>
</table>

<sub>Fire Shield ist ein privates Projekt und nicht mit Amazon verbunden. „Amazon“, „Fire“ und „Alexa“ sind Marken der Amazon.com, Inc. Nutzung auf eigene Verantwortung.</sub>

<div align="center">
<br>
<sub>Gemacht mit 🔥 von <a href="https://github.com/FGSeRaser">FGSeRaser</a></sub>
</div>
