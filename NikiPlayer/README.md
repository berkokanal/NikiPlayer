# Niki Player 🇦🇱 ❤ 🇽🇰

Luajtës IPTV për Android dhe Android TV (M3U dhe Xtream). Nuk ofron kanale; përdor listën tënde.

## Si ta marrësh APK-në dhe ta instalosh në TV

1. Krijo një repo të re në GitHub (p.sh. `NikiPlayer`) dhe ngarko gjithë përmbajtjen e këtij folderi (përfshirë folderin `.github`).
2. Shko te **Actions** dhe prit që "Build Niki Player APK" të përfundojë (rreth 5-8 min). Mund ta nisësh edhe me dorë me "Run workflow".
3. APK del te **Releases → Niki Player (latest)**.
4. Në TV instalo aplikacionin **Downloader**, lejo "Install unknown apps" për të, dhe shkruaj linkun:

   `https://github.com/EMRI_YT/NikiPlayer/releases/download/latest/NikiPlayer.apk`

   (ndrysho `EMRI_YT` me username-in tënd dhe `NikiPlayer` me emrin e repos; repo duhet të jetë publike).

## Përdorimi
- **Shto playlistë**: M3U URL ose Xtream (server, përdorues, fjalëkalim).
- Në luajtës (telekomandë): ↑/↓ ose CH+/CH- ndërron kanalin, OK ndalon/vazhdon, Back del.
- ☆ shton kanalin te të preferuarat.

## Ndërtimi vendor
Hape folderin në Android Studio (Hedgehog ose më i ri) dhe shtyp Run.
