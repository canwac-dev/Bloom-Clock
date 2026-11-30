# Bloom Clock

Çiçek/rozet şeklinde kadranlara sahip, Material You esinli bir **saat uygulaması** (Android). Alarm, dünya saati, sayaç, kronometre ve uyku vakti tek yerde.

## Özellikler

- **Alarm:** Kaydırmalı saat seçici, gün seçimi, ertele/kapat, kilit ekranında ve ekran kapalıyken çalışır.
- **Telefon alarm sesleri:** Cihazdaki alarm seslerinden seçim (Android'in kendi ses seçicisi).
- **Dünya saati, sayaç, kronometre, uyku vakti.**
- **5 saat tarzı:** Daire, Yonca, Rozet, Rakam, Gün. Ana ekranda duvar saati ve widget.
- **3 tema:** Mavi, siyah, kırmızı.
- **3 dil:** Türkçe, English, Deutsch.

## Nasıl çalışır?

Arayüz tek bir HTML dosyasıdır (`app/src/main/assets/index.html`) ve Android'de WebView içinde çalışır. Gerçek alarm, bildirim ve widget gibi sisteme özel kısımlar Kotlin ile yazılmıştır (`app/src/main/java/com/saat/app`). İkisi `Bridge.kt` üzerinden konuşur.

Arayüzü denemek için `index.html` dosyasını doğrudan tarayıcıda açabilirsiniz. Alarm sesi, widget ve titreşim gibi Android'e özel özellikler tarayıcıda çalışmaz.

## Derleme

1. [Android Studio](https://developer.android.com/studio) ile bu klasörü açın.
2. Gradle senkronizasyonunun bitmesini bekleyin.
3. **Build > Generate App Bundles or APKs > Generate APKs** ile APK oluşturun.

Gereksinimler: Android 8.1+ (API 27), Android SDK 34.

## İzinler

Bildirim, tam zamanlı alarm ve pil optimizasyonundan muaf olma. Bazı telefonlarda (örneğin Huawei) uygulama başlatma ayarından **Elle yönet** ile arka planda çalışmaya izin vermeniz gerekir.

## Lisans

[MIT](LICENSE)
