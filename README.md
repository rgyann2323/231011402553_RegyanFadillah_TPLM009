# POS Application - Spring Boot

Aplikasi Point of Sale (POS) berbasis REST API menggunakan Spring Boot, Spring Data JPA, dan PostgreSQL.

---

## Teknologi yang Digunakan

- Java 17
- Spring Boot 4.0.5
- Spring Data JPA
- PostgreSQL
- Swagger UI (springdoc-openapi)

---

## Cara Menjalankan Aplikasi

```bash
./gradlew bootRun
```

Setelah berjalan, buka Swagger UI di:
```
http://localhost:8080/swagger-ui.html
```

---

## Struktur Project

```
src/main/java/com/unpam/pos/
├── model/          → Entity / tabel database
├── repository/     → Akses database (query)
├── service/        → Logika bisnis
└── controller/     → Endpoint REST API
```

---

## Langkah Menambah Fitur Baru

Ikuti urutan ini setiap kali ingin menambah fitur baru. Jangan lewati satu pun langkah.

### Urutan Wajib

```
Model → Repository → Service → Controller
```

---

### Step 1 — Model

Buat file entity di folder `model/`. File ini merepresentasikan tabel di database.

**Contoh: `Category.java`**

```java
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    // getters & setters
}
```

**Penjelasan:**
| Anotasi | Fungsi |
|---|---|
| `@Entity` | Menandai class ini sebagai tabel database |
| `@Table(name = "categories")` | Nama tabel di database |
| `@Id` | Primary key |
| `@GeneratedValue` | ID otomatis bertambah (auto increment) |

---

### Step 2 — Repository

Buat interface di folder `repository/`. File ini mengurus semua operasi ke database (CRUD).

**Contoh: `CategoryRepository.java`**

```java
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Cari berdasarkan nama (tidak case sensitive)
    List<Category> findByNameContainingIgnoreCase(String name);
}
```

**Penjelasan:**
- Dengan extends `JpaRepository`, kita sudah mendapat method `findAll()`, `findById()`, `save()`, `deleteById()` secara otomatis tanpa perlu menulis kode.
- Method tambahan cukup ditulis namanya saja, Spring otomatis tahu cara querynya.

---

### Step 3 — Service

Buat class di folder `service/`. File ini berisi logika bisnis aplikasi. Controller tidak boleh langsung memanggil Repository — harus lewat Service.

**Contoh: `CategoryService.java`**

```java
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getById(Long id) {
        return categoryRepository.findById(id);
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }

    public List<Category> search(String name) {
        return categoryRepository.findByNameContainingIgnoreCase(name);
    }
}
```

**Penjelasan:**
- `@Service` → menandai class ini sebagai komponen layanan
- `@Autowired` → Spring otomatis menyuntikkan (inject) objek Repository ke sini
- Semua logika bisnis ditulis di sini, bukan di Controller

---

### Step 4 — Controller

Buat class di folder `controller/`. File ini menerima request dari client (Postman, browser, dll) dan mengembalikan response.

**Contoh: `CategoryController.java`**

```java
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // GET semua data
    @GetMapping
    public List<Category> getAll() {
        return categoryService.getAll();
    }

    // GET berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return categoryService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST tambah data baru
    @PostMapping
    public Category create(@RequestBody Category category) {
        return categoryService.save(category);
    }

    // PUT update data
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @RequestBody Category details) {
        return categoryService.getById(id)
                .map(c -> {
                    c.setName(details.getName());
                    c.setDescription(details.getDescription());
                    return ResponseEntity.ok(categoryService.save(c));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE hapus data
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return categoryService.getById(id)
                .map(c -> {
                    categoryService.delete(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
```

**Penjelasan:**
| Anotasi | Fungsi |
|---|---|
| `@RestController` | Menandai class ini sebagai REST Controller |
| `@RequestMapping("/api/categories")` | Base URL untuk semua endpoint di class ini |
| `@GetMapping` | Menangani HTTP GET |
| `@PostMapping` | Menangani HTTP POST |
| `@PutMapping` | Menangani HTTP PUT |
| `@DeleteMapping` | Menangani HTTP DELETE |
| `@PathVariable` | Mengambil nilai dari URL, misal `/api/categories/1` |
| `@RequestBody` | Mengambil data dari body request (format JSON) |

---

### Step 5 — Test

Jalankan aplikasi dan buka Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

Semua endpoint yang baru dibuat akan muncul otomatis. Test setiap endpoint:

| Method | URL | Fungsi |
|---|---|---|
| GET | `/api/categories` | Ambil semua kategori |
| GET | `/api/categories/{id}` | Ambil kategori by ID |
| POST | `/api/categories` | Tambah kategori baru |
| PUT | `/api/categories/{id}` | Update kategori |
| DELETE | `/api/categories/{id}` | Hapus kategori |

---

## Ringkasan Aturan

1. **Selalu ikut urutan:** Model → Repository → Service → Controller
2. **Controller** hanya boleh memanggil **Service**, tidak boleh langsung ke Repository
3. **Service** berisi logika bisnis, **bukan** Controller
4. **Repository** hanya untuk akses database, tidak ada logika bisnis di sini
5. Setiap fitur baru = 4 file baru (1 per layer)
