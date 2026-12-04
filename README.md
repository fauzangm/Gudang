# Gudang — Aplikasi Stok Gudang Offline-First

Aplikasi Android untuk mencatat stok barang gudang yang **tetap berjalan penuh tanpa internet**.
Setiap perubahan data **tercatat sebagai riwayat yang tidak bisa diubah**, lalu dikirim ke server otomatis begitu HP kembali online.

Aplikasi ini dibuat untuk menjawab tiga kebutuhan:

1. **Data tidak boleh hilang**, walaupun gudang jauh dari sinyal, HP mati, atau aplikasi tertutup paksa.
2. **Kecurangan harus bisa dilacak**, misalnya stok diubah diam-diam, data dihapus, atau jam HP dimundurkan.
3. **Error di lokasi jauh harus diketahui** tanpa perlu memegang HP-nya langsung.

> Versi saat ini adalah **APK demo**. Belum terhubung ke server sungguhan: pengiriman data berupa *fake request* yang meniru proses kirim ke server. Semua data dan riwayat tersimpan di HP.

---

## Fitur

| Fitur | Keterangan |
|---|---|
| **Daftar stok** | Cari berdasarkan SKU, nama, atau lokasi rak. Setiap item menampilkan qty, satuan, lokasi, dan titik status sinkron. |
| **Tambah / ubah item** | Form SKU, nama, qty, satuan, lokasi rak, catatan. SKU tidak boleh kembar. |
| **Detail + riwayat** | Setiap item punya timeline perubahan: siapa, kapan, dan apa yang berubah (misal `Qty: 100 → 90`). |
| **Arsip (pengganti hapus)** | Item yang "dihapus" masuk ke Arsip dulu dan bisa **dipulihkan** oleh operator kapan saja. |
| **Hapus permanen** | Hanya dari Arsip, wajib **alasan + PIN SPV**. Riwayat item tetap tersimpan selamanya. |
| **Riwayat perubahan** | Semua catatan perubahan di HP, bisa difilter: Menunggu / Tersinkron / Ditolak. |
| **Status sinkron** | Banner di atas layar selalu menunjukkan: online/offline dan berapa perubahan yang menunggu dikirim. |

---

## Alur Aplikasi

### Siklus hidup sebuah item

```
Tambah ──► Ubah (berkali-kali) ──► Arsipkan ──► Pulihkan ──► (aktif lagi)
                                        │
                                        └──► Hapus permanen (alasan + PIN SPV)
```

Setiap panah di atas = **1 catatan riwayat** yang tersimpan permanen.

### Saat menyimpan data

```
Operator menekan Simpan
   │
   ├─ 1. Data item disimpan di HP
   ├─ 2. Catatan riwayat dibuat di saat yang sama (keduanya berhasil, atau keduanya batal)
   │
   └─ 3. Catatan masuk antrian kirim
            │
            ├─ Ada internet   → dikirim ke server → status "Tersinkron"
            └─ Tidak ada      → tetap aman di HP, dikirim otomatis begitu online
                                (walau aplikasi ditutup atau HP direstart)
```

### Hapus permanen

```
Arsip → pilih item → "Hapus permanen"
   → isi alasan
   → SPV memasukkan PIN
   → item dihapus, riwayat tetap ada (tercatat: alasan + disetujui oleh SPV)
   → PIN salah ditolak dan percobaannya ikut tercatat
```

---

## Bagaimana Kecurangan Dilacak

Setiap catatan riwayat diberi "segel" yang membuat manipulasi bisa terdeteksi oleh server:

| Pengaman | Yang bisa dideteksi |
|---|---|
| **Nomor urut** per HP (1, 2, 3, …) | Ada catatan yang dihapus (nomornya loncat) |
| **Rantai hash** (tiap catatan terkunci ke catatan sebelumnya) | Isi catatan diedit |
| **Tanda tangan digital** dengan kunci yang tersimpan aman di HP dan tidak bisa disalin | Catatan palsu dibuat di luar aplikasi |
| **Jam HP + jam internal sejak menyala** | Jam HP dimajukan / dimundurkan |
| **Hapus = Arsip**, hapus permanen butuh PIN SPV | Data hilang tanpa jejak |
| **Log error** ikut dikirim ke server | Masalah di HP yang lokasinya jauh |

Catatan riwayat bersifat **hanya-tambah**: aplikasi tidak menyediakan cara mengubah atau menghapusnya.
Pemeriksaan segel dilakukan oleh server saat data diterima (akan aktif saat backend sungguhan tersedia).

---

## Cara Mencoba (APK Demo)

1. Install APK di HP Android 7.0 ke atas (izinkan *install dari sumber tidak dikenal*).
2. **Tambah beberapa item** dengan tombol **+**.
3. **Coba offline:** nyalakan *mode pesawat*, lalu tambah/ubah item. Banner menunjukkan *"Offline · n perubahan aman tersimpan lokal"*.
4. **Kembali online:** matikan mode pesawat. Data terkirim otomatis, banner berubah menjadi *"Online · semua data tersinkron"*.
5. **Lihat riwayat:** buka item untuk melihat timeline perubahannya, atau menu **⋮ → Riwayat Perubahan** untuk semua catatan.
6. **Arsip & hapus permanen:** buka item → **Arsipkan**. Di menu **⋮ → Arsip**, pilih **Pulihkan** atau **Hapus permanen**.
   PIN SPV untuk demo: **`123456`**.

---

## Batasan Versi Demo

- Belum ada server sungguhan. Data "dikirim" secara simulasi, dan pemeriksaan segel anti-curang akan aktif setelah backend tersedia.
- Belum ada login; pengguna demo adalah `operator-01` dan SPV `spv-01`.
- PIN SPV masih tetap (`123456`). Pada versi produksi, PIN dibuat per SPV dan diverifikasi oleh server.

---

## Informasi Teknis Singkat

- **Platform:** Android (minimal Android 7.0 / API 24)
- **Teknologi:** Kotlin, Jetpack Compose (Material 3), Room (database lokal), WorkManager (pengiriman di latar belakang), Hilt, Android Keystore (tanda tangan ECDSA P-256)
- **Pola:** Offline-first + Outbox Pattern; arsitektur MVVM + Clean Architecture per fitur

Build APK debug:

```bash
./gradlew :app:assembleDebug
# hasil: app/build/outputs/apk/debug/app-debug.apk
```

Unit test:

```bash
./gradlew :app:testDebugUnitTest
```
