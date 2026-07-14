# E-Commerce Android App - Praktikum MVP & MVVM

Aplikasi E-Commerce sederhana yang mengimplementasikan arsitektur **MVP** dan **MVVM** sesuai dengan modul praktikum.

## 📱 Fitur Aplikasi

### Bagian 1: Arsitektur MVP
- ✅ **Login** - Form login dengan validasi menggunakan DummyJSON API
- ✅ **Daftar Produk** - Menampilkan list produk dari API

### Bagian 2: Arsitektur MVVM  
- ✅ **Detail Produk** - Menampilkan detail produk dengan ViewModel
- ✅ **Keranjang Belanja** - Menyimpan produk ke database lokal (Room)

## 🏗️ Struktur Proyek

```
com.kampus.ecommerce
├── data/
│   ├── api/           # RetrofitClient & ApiService
│   ├── local/         # Room Database (AppDatabase, CartDao, CartEntity)
│   ├── model/         # Data classes (LoginModel, ProductModel)
│   └── repository/    # ProductRepository & CartRepository
└── ui/
    ├── login/         # MVP: LoginActivity, LoginPresenter, LoginContract
    ├── product/       # MVP: ProductListActivity, ProductPresenter, ProductContract
    ├── detail/        # MVVM: DetailActivity, DetailViewModel
    └── cart/          # MVVM: CartActivity, CartViewModel
```

## 🔧 Teknologi yang Digunakan

- **Kotlin** - Bahasa pemrograman
- **Retrofit 2.9.0** - HTTP client untuk API calls
- **Room 2.6.1** - Local database (SQLite)
- **Coroutines 1.8.1** - Asynchronous programming
- **ViewModel & LiveData** - MVVM components
- **Glide 4.16.0** - Image loading
- **Material Design 3** - UI components

## 🚀 Cara Menjalankan

### Prasyarat
- Android Studio (terbaru)
- JDK 17 atau lebih tinggi
- Android SDK API Level 24-36
- Koneksi internet (untuk API calls)

### Langkah-langkah

1. **Clone atau buka proyek di Android Studio**
   ```bash
   cd me-kotlin-arch
   ```

2. **Sync Gradle**
   - Android Studio akan otomatis sync dependencies
   - Atau jalankan: `./gradlew build`

3. **Jalankan di Emulator atau Device**
   - Klik tombol Run (▶️) di Android Studio
   - Atau via command line:
     ```bash
     ./gradlew installDebug
     ```

4. **Build APK**
   ```bash
   export ANDROID_HOME=~/Library/Android/sdk
   export JAVA_HOME=$(/usr/libexec/java_home)
   ./gradlew assembleDebug
   ```
   APK akan tersimpan di: `app/build/outputs/apk/debug/app-debug.apk`

## 🔑 Login Credentials (Demo)

Gunakan kredensial berikut untuk login:

- **Username**: `emilys`
- **Password**: `emilyspass`

Atau kredensial lain dari [DummyJSON Users](https://dummyjson.com/users)

## 📖 API Endpoints

Aplikasi menggunakan **DummyJSON** (https://dummyjson.com):

1. **Login**: `POST /auth/login`
2. **List Produk**: `GET /products`
3. **Detail Produk**: `GET /products/{id}`

## 🎯 Implementasi Arsitektur

### MVP Pattern (Login & Product List)

**Contract** mendefinisikan kontrak antara View dan Presenter:
```kotlin
interface LoginContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun onLoginSuccess(token: String)
        fun onLoginError(message: String)
    }
    
    interface Presenter {
        fun doLogin(username: String, pass: String)
        fun onDestroy()
    }
}
```

**Presenter** menangani business logic:
- Tidak ada referensi langsung ke Android framework
- Semua logika API calls dilakukan di Presenter
- View hanya menerima hasil melalui callback

### MVVM Pattern (Detail & Cart)

**ViewModel** mengelola UI state:
```kotlin
class DetailViewModel(application: Application) : AndroidViewModel(application) {
    private val _product = MutableLiveData<Product?>()
    val product: LiveData<Product?> = _product
    
    fun loadProduct(productId: Int) {
        viewModelScope.launch {
            // Load data
        }
    }
}
```

**Activity/Fragment** observe LiveData:
```kotlin
viewModel.product.observe(this) { product ->
    // Update UI
}
```

## 💾 Database Lokal (Room)

Keranjang belanja menggunakan Room Database:

```kotlin
@Entity(tableName = "cart_table")
data class CartEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int
)
```

Data persisten dan tetap ada meski aplikasi ditutup.

## ⚠️ Error Handling

Aplikasi menangani error dengan baik:
- ✅ Validasi input kosong
- ✅ No internet connection detection
- ✅ API error responses
- ✅ Loading states
- ✅ Toast/Snackbar notifications

## 🎨 UI/UX

- Material Design 3 components
- Loading indicators saat fetch data
- RecyclerView dengan DiffUtil untuk performa optimal
- Image caching dengan Glide
- Responsive layout
- Adaptive icons

## 📝 Catatan Penting

1. **MVP vs MVVM**:
   - MVP: Presenter sebagai perantara View-Model (tightly coupled)
   - MVVM: ViewModel tidak tahu tentang View (loosely coupled via LiveData)

2. **Coroutines**:
   - Semua API calls menggunakan coroutines
   - ViewModelScope untuk auto-cancellation
   - Dispatcher.IO untuk database operations

3. **Repository Pattern**:
   - Single source of truth
   - Memisahkan data source (API/Database) dari UI

## 🧪 Testing

Untuk menjalankan unit tests:
```bash
./gradlew test
```

Untuk instrumentation tests:
```bash
./gradlew connectedAndroidTest
```

## 📦 Build Variants

- **debug**: Development build dengan logging
- **release**: Production build (ProGuard enabled)

## 📄 License

Proyek ini dibuat untuk keperluan praktikum.

---

**Selamat Belajar Arsitektur Android!** 🚀
