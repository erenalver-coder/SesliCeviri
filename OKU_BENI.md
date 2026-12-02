# Sesli Çeviri

İki kişinin karşılıklı konuşarak anlaşması için tam ekran çalışan çeviri uygulaması.

## Nasıl kullanılır
- En üstten iki dili seçin: **kırmızı** mikrofon soldaki dil, **mavi** mikrofon sağdaki dil. Ortadaki ok düğmesi iki dili yer değiştirir.
- Konuşacak kişi kendi rengindeki mikrofona **basılı tutar**, konuşur, sonra bırakır.
- Konuşulan cümle ekrana yazılır, hemen altına karşı tarafın diline çevirisi gelir.
- Çeviri ayrıca sesli okunur (sağ üstteki hoparlör düğmesiyle kapatılabilir). Bir baloncuğa dokununca çeviri tekrar okunur.
- Sohbeti temizlemek için konuşma alanına uzun basın.

Gerekenler: Android 8.0 veya üzeri, internet bağlantısı, telefonda Google uygulaması (ses tanıma için).

## APK nasıl alınır

### Yol 1: GitHub ile, bilgisayara hiçbir şey kurmadan
1. github.com'da ücretsiz hesap açın, **New repository** ile boş bir depo oluşturun.
2. **uploading an existing file** bağlantısıyla bu klasörün içindeki her şeyi (gizli `.github` klasörü dahil) sürükleyip bırakın, **Commit changes** deyin.
   - Not: `.github` klasörü sürükle-bırakta görünmüyorsa, depoda **Add file → Create new file** deyip ad olarak `.github/workflows/apk.yml` yazın ve bu dosyanın içeriğini yapıştırın.
3. Deponun **Actions** sekmesine geçin. "APK oluştur" işi yaklaşık 3–5 dakikada biter.
4. Biten işe tıklayın; en altta **Artifacts** bölümünde `SesliCeviri-apk` var. İndirin, zip'i açın, `SesliCeviri.apk` dosyasını telefona atıp kurun.

### Yol 2: Android Studio ile
1. Android Studio'yu açın, **Open** ile bu klasörü seçin. İlk açılışta gerekli dosyaları kendisi indirir.
2. Menüden **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. APK şurada oluşur: `app/build/outputs/apk/debug/app-debug.apk`

### Telefona kurarken
Android "bilinmeyen kaynaklardan yükleme" izni ister; bir kez izin vermeniz yeterli. İlk açılışta mikrofon iznini onaylayın.

## Çeviri altyapısı
Çeviri için Google Translate'in anahtar gerektirmeyen web adresi kullanılır (`translate.googleapis.com`). Ücretsizdir ama resmi bir hizmet değildir; Google çok yoğun kullanımda geçici olarak sınırlayabilir. Ses tanıma ve sesli okuma için telefonun kendi Google servisleri kullanılır.
