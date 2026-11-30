<div align="center">

# 🌸 Bloom Clock

**Çiçek şeklinde kadranlı, alarmdan uyku vaktine her şeyi içeren Android saat uygulaması.**

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-native-7F52FF?logo=kotlin&logoColor=white)
![HTML](https://img.shields.io/badge/UI-HTML%20%2B%20JS-E34F26?logo=html5&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-27-blue)
![License](https://img.shields.io/badge/license-MIT-green)

[Özellikler](#-özellikler) · [Ekran görüntüleri](#-ekran-görüntüleri) · [Kurulum](#-kurulum) · [Nasıl çalışır](#-nasıl-çalışır) · [English](#-english)

</div>

---

## ✨ Özellikler

| | |
|---|---|
| ⏰ **Alarm** | Kaydırmalı saat seçici (saat/dakika), gün seçimi, ertele ve kapat. Ekran kapalıyken ve kilit ekranında da çalar. |
| 🔔 **Telefon alarm sesleri** | Cihazdaki alarm seslerinden seçim, Android'in kendi ses seçicisiyle. Titreşim ve ses seviyesi ayarlı. |
| 🌍 **Dünya saati** | Şehir ekleyin, saat farkını görün. |
| ⏳ **Sayaç** | Birden fazla sayaç, hazır süreler, halka animasyonu. |
| ⏱️ **Kronometre** | Tur kaydı ile. |
| 🛏️ **Uyku vakti** | Yatış ve uyanış saatini seçin, uyku süresini görün. |
| 🕰️ **5 saat tarzı** | Daire, Yonca, Rozet, Rakam, Gün. Ana ekranda duvar saati olarak gösterilir. |
| 📱 **Ana ekran widget'ı** | Analog saat widget'ı. |
| 🎨 **3 tema** | Mavi, siyah, kırmızı. |
| 🌐 **3 dil** | Türkçe, English, Deutsch. Dil değişince açılış animasyonu yeniden oynar. |
| 🔒 **Gizlilik** | Hesap yok, internet gerekmez, veriler yalnızca telefonda kalır. |

## 🖼️ Ekran görüntüleri

> Buraya ekran görüntülerinizi ekleyin. `docs/` klasörüne koyup şöyle bağlayabilirsiniz:
>
> `![Alarm](docs/alarm.png)`

| Alarm | Saat seçici | Ayarlar |
|:---:|:---:|:---:|
| _görsel ekleyin_ | _görsel ekleyin_ | _görsel ekleyin_ |

## 🚀 Kurulum

### Gereksinimler
- [Android Studio](https://developer.android.com/studio) (güncel sürüm)
- Android SDK 34
- Android 8.1+ (API 27) bir telefon

### Adımlar
1. Depoyu indirin veya klonlayın.
2. Android Studio'da **File > Open** ile Android projesinin klasörünü seçin (içinde `app` ve `build.gradle.kts` bulunan klasör).
3. Gradle senkronizasyonunun bitmesini bekleyin.
4. APK için: **Build > Generate App Bundles or APKs > Generate APKs**.
5. `app/build/outputs/apk/debug/app-debug.apk` dosyasını telefona atıp kurun.

Doğrudan telefona kurmak için telefonda **Geliştirici seçenekleri > USB hata ayıklama**'yı açın, telefonu bağlayın ve **Run ▶** tuşuna basın.

### Sadece arayüzü denemek
`app/src/main/assets/index.html` dosyasını Chrome veya Edge'de açın. Telefon görünümü için **F12**, ardından **Ctrl+Shift+M**. Alarm çalma, widget, titreşim ve telefon sesleri gibi Android'e özel özellikler tarayıcıda çalışmaz.

## 🔐 İzinler

| İzin | Neden |
|---|---|
| Bildirim | Alarm bildirimi |
| Tam zamanlı alarm | Alarmın tam saatinde çalması |
| Tam ekran bildirim | Kilit ekranında alarm ekranı |
| Ön plan servisi (medya) | Alarm sesinin kesilmeden çalması |
| Titreşim, uyanık kalma | Titreşim ve ekranın açılması |
| Açılışta başlat | Telefon yeniden başlayınca alarmları tekrar kurmak |
| Pil optimizasyonu | Arka planda alarmın kapatılmaması |

> **Huawei ve bazı Xiaomi/Oppo telefonlar:** Alarmın kapalıyken çalması için **Ayarlar > Pil > Uygulama başlatma > Bloom Clock > Elle yönet** yolundan otomatik başlatma, ikincil başlatma ve arka planda çalıştırmayı açın.

## 🧩 Nasıl çalışır

Uygulama iki katmandan oluşur:

```
┌──────────────────────────────┐
│  WebView                     │   HTML + CSS + JavaScript
│  index.html (tüm arayüz)     │   ekranlar, tema, dil, animasyon
└──────────────┬───────────────┘
               │  JavaScript köprüsü (Bridge.kt)
┌──────────────▼───────────────┐
│  Kotlin (native)             │   alarm, bildirim, widget,
│                              │   ses seçici, yeniden başlatma
└──────────────────────────────┘
```

Arayüz alarmlarını her değişiklikte Kotlin tarafına gönderir. Alarmı Android'in `AlarmManager` servisi kurar, bu yüzden uygulama kapalıyken bile çalar.

### Proje yapısı

```
app/src/main/
├── assets/index.html            # tüm arayüz
├── java/com/saat/app/
│   ├── MainActivity.kt          # WebView ve izinler
│   ├── Bridge.kt                # JavaScript ↔ Kotlin köprüsü
│   ├── Alarms.kt                # alarm kurma ve saklama
│   ├── AlarmReceiver.kt         # alarm zamanı geldiğinde tetiklenir
│   ├── AlarmService.kt          # ses ve titreşim (ön plan servisi)
│   ├── AlarmActivity.kt         # kilit ekranı alarm ekranı (Kapat/Ertele)
│   ├── BootReceiver.kt          # yeniden başlatınca alarmları kurar
│   ├── ClockWidget.kt           # ana ekran widget'ı
│   └── ClockDraw.kt             # widget saat çizimi
└── res/                         # simgeler, widget düzeni
```

## 🗺️ Yol haritası

- [ ] Widget boyutu ve tarzının ayarlarla bağlanması
- [ ] Alarm için yavaş yükselen ses
- [ ] Yeni saat tarzları ve temalar
- [ ] Alarmı kapatmak için görev (matematik sorusu vb.)
- [ ] Yedekleme ve geri yükleme

## 🤝 Katkı

Hata bildirimi ve öneriler için **Issues** bölümünü kullanabilirsiniz. Hata bildirirken telefon modelini ve mümkünse kısa bir ekran videosunu ekleyin.

## 📄 Lisans

[MIT](LICENSE)

---

<a id="-english"></a>

## 🇬🇧 English

**Bloom Clock** is an Android clock app with flower-shaped dials.

- **Alarms** with a scrolling time picker, repeat days, snooze and dismiss. Works with the screen off and on the lock screen.
- **Device alarm sounds** through Android's own sound picker.
- **World clock, timer, stopwatch and bedtime.**
- **5 clock styles** (Circle, Clover, Badge, Numeral, Day), a wall clock and a home screen widget.
- **3 themes** (blue, black, red) and **3 languages** (Türkçe, English, Deutsch).
- **No account, no internet needed.** Data stays on your phone.

### Build

1. Open the Android project folder in Android Studio and let Gradle sync.
2. **Build > Generate App Bundles or APKs > Generate APKs**.
3. Install `app/build/outputs/apk/debug/app-debug.apk` on your phone (Android 8.1+).

### Tech stack

HTML/CSS/JavaScript in a WebView for the UI, Kotlin for alarms, notifications and the widget, Gradle for the build. Min SDK 27, target SDK 34.

On some phones (Huawei, Xiaomi, Oppo) you must allow background and auto-start for the app, otherwise alarms may not ring when the app is closed.
