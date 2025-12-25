# 🚗 Akıllı Otopark Sistemi (39 PARK)

Bu proje, Java (Swing) kullanılarak geliştirilmiş bir otopark otomasyon sistemidir. Kullanıcılar (araç sahipleri) ve yöneticiler için ayrı giriş ekranları sunar.

## 📋 Özellikler

- **Admin Paneli:**
  - Yönetici girişi.
  - Yeni araç/kullanıcı ekleme.
  - Araç/kullanıcı silme.
  - Araç/kullanıcı listeleme.
- **Kullanıcı Paneli:**
  - Plaka ve şifre ile giriş.
  - Park yeri durumlarını görüntüleme (Observer Design Pattern kullanılmıştır).
- **Veritabanı Entegrasyonu:** MS SQL Server ile veriler saklanır.

## 🛠 Gereksinimler

Projenin çalışması için bilgisayarınızda aşağıdakilerin kurulu olması gerekir:

1.  **Java Development Kit (JDK):** 8 veya üzeri.
2.  **Microsoft SQL Server:** (Localhost üzerinden çalışır).
3.  **MSSQL JDBC Driver:** Projeye dahil edilmelidir.

## 🚀 Kurulum

### 1. Veritabanı Kurulumu

Proje klasöründe bulunan SQL dosyalarını aşağıdaki sırayla çalıştırın:

1.  **`user_setup.sql`:** Önce bu dosyayı çalıştırın. `AkilliOtoparkDB` veritabanını ve kullanıcı tablosunu oluşturur.
2.  **`admin_setup.sql`:** Daha sonra bu dosyayı çalıştırın. `admin` tablosunu oluşturur.

Adımlar:
1.  SSMS'i açın.
2.  Dosyaları sırasıyla (Open File -> Execute) çalıştırın.

**Not:** Ayrıca `ParkAlanlari` tablosuna da ihtiyaç duyulabilir (kodlarda `dbo.ParkAlanlari` referansı bulunmaktadır). Eğer kodda bu tablo otomatik oluşturulmuyorsa, benzer bir yapı ile manuel oluşturmanız gerekebilir. `ParkDAO.java` dosyasına göre `parkKodu, durum, plaka` sütunlarına sahip olmalıdır.

### 2. Proje Ayarları

Proje içerisindeki veritabanı bağlantı bilgileri kod içerisine gömülüdür. Kendi veritabanı kullanıcı adı ve şifrenize göre aşağıdaki dosyaları düzenlemeniz GEREKEBİLİR:

*   **Dosya:** `src/Main.java` (Satır ~116)
*   **Dosya:** `src/ParkDAO.java` (Satır ~13)

Mevcut ayarlar:
- **Kullanıcı Adı:** `xxxx`
- **Şifre:** `xxx`

Eğer kendi SQL Server kullanıcınız farklıysa, bu kısımları kod içerisinde değiştirin.

## ▶️ Çalıştırma

1.  Projeyi tercih ettiğiniz bir IDE'de (IntelliJ IDEA, Eclipse vb.) açın.
2.  `src/Main.java` dosyasını çalıştırın.
3.  Giriş ekranı açılacaktır.

## 🔑 Giriş Bilgileri

### Admin Girişi
- **Kullanıcı Adı:** admin
- **Şifre:** 12345 (Veritabanında `1234` olabilir, kodda kontrol `12345` olarak görünüyor, `Main.java` satır 97'ye dikkat edin!)

### Kullanıcı Girişi (Örnek)
- **Plaka:** 59 NK 39
- **Şifre:** 2811

## 📂 Dosya Yapısı

- `Main.java`: Giriş ekranı ve ana başlatıcı.
- `AdminFrame.java`: Yönetici paneli arayüzü.
- `ParkUI.java`: Kullanıcı park yeri görüntüleme ekranı.
- `ParkDAO.java`: Veritabanı işlemleri (Data Access Object).
- `ParkSubject`, `ParkObserver`: Observer pattern arayüzleri.

## 1247008019 ZEYNEP NUR DİLMAN
## 1247008007 EYLÜL KAY
