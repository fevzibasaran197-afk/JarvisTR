# Jarvis TR - Android Sesli & Ekran Kontrollü Asistan

Bu proje **Hey Jarvis / Hey Friday** uyandırma kelimesiyle çalışan, Türkçe sesli komutları anlayan ve **Erişilebilirlik (AccessibilityService)** izni ile ekran kontrolü yapan açık kaynak bir Android Studio (Kotlin) projesidir.

## Neler Yapabilir?
- **Uygulama açıp arama yerine yazma:** `"Hey Jarvis YouTube aç arama yerine Barış Manço yaz"`
- **Chrome araması:** `"Hey Jarvis Chrome aç arama yerine hava durumu yaz"`
- **Uygulama açma:** `"Hey Jarvis WhatsApp aç"`, `"Hey Jarvis Spotify aç"`
- **Ekrana yazı yazma:** `"Hey Jarvis ekrana merhaba yaz"`
- **Ekranda tıklama:** `"Hey Jarvis abone ol tıkla"`
- **Sistem kontrolü:** `"geri git"`, `"ana ekran"`, `"aşağı kaydır"`, `"yukarı kaydır"`, `"bildirimler"`, `"son uygulamalar"`

## APK Nasıl Üretilir?

### Yöntem 1: GitHub Actions (Bilgisayara Android Studio kurmadan)
1. Bu klasörü yeni bir GitHub reposuna yükleyin.
2. GitHub'da **Actions** sekmesine girip **Build Jarvis TR APK** iş akışını çalıştırın.
3. İşlem bitince **Artifacts** altından `JarvisTR-debug-apk` dosyasını indirip telefonunuza kurun.

### Yöntem 2: Android Studio ile
1. Android Studio'yu açıp **Open** diyerek `JarvisTR` klasörünü seçin.
2. Gradle senkronizasyonunun bitmesini bekleyin.
3. Üst menüden **Build > Build Bundle(s) / APK(s) > Build APK(s)** yolunu izleyin.
4. Oluşan `app/build/outputs/apk/debug/app-debug.apk` dosyasını telefonunuza aktarıp kurun.

## Erişilebilirlik İznini Açma (Android 13/14+)
1. APK'yı kurduktan sonra uygulamayı açıp **1. Erişilebilirlik İznini Aç** butonuna basın.
2. Eğer seçenek gri/kilitli görünüyorsa: **Ayarlar > Uygulamalar > Jarvis TR > Sağ üst 3 nokta > Kısıtlanmış ayarlara izin ver** adımını uygulayın.
3. Ardından **Erişilebilirlik > Yüklü Uygulamalar > Jarvis TR Ekran Kontrolü** anahtarını açın.
4. Uygulamaya dönüp **2. Hey Jarvis Dinlemeyi Başlat** butonuna basın ve mikrofon iznini onaylayın.
