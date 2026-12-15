# Dungeon & Arena Tactical Engine

Game teks/terminal *turn-based dungeon crawler* berbasis **Java 17** dan **Maven** yang dirancang untuk mendemonstrasikan konsep Pemrograman Berorientasi Objek (OOP) Lanjut secara eksplisit, terstruktur, dan dapat diuji melalui unit test otomatis maupun eksekusi interaktif.

## Prasyarat

- **JDK 17** atau lebih baru (`java -version`)
- **Apache Maven 3.8+** (`mvn -version`)

## 1. Clone & Build Proyek

```bash
git clone https://github.com/emilnajmil/dungeon-arena-engine.git
cd dungeon-arena-engine
mvn clean compile
```

## 2. Menjalankan Pengujian Otomatis (Unit Test)

Proyek ini dilengkapi **98 unit test** (24 kelas pengujian) menggunakan **JUnit 5** dan **Mockito** dengan assertion JVM (`-ea`) aktif secara default melalui konfigurasi `maven-surefire-plugin` di `pom.xml`.

Jalankan seluruh pengujian:

```bash
mvn clean test
```

Contoh menjalankan kelas pengujian tertentu untuk memeriksa konsep spesifik:

| Fokus Pengujian | Perintah |
|---|---|
| Substitusi LSP & hierarki entitas | `mvn test -Dtest=LspSubstitutionTest,BadTrainingDummyTest` |
| Generics, Wildcard, & Comparator | `mvn test -Dtest=LootBagTest,ItemComparatorsTest` |
| Enum, Anotasi `@SkillRule`, & Refleksi | `mvn test -Dtest=SkillRegistryTest,DamageTypeTest,TurnPhaseTest` |
| Hierarki Exception & Parsing Level | `mvn test -Dtest=ExceptionHierarchyTest,LevelLoaderTest` |
| Mocking & Dependency Injection (`DamageCalculator`, `BattleEngine`) | `mvn test -Dtest=DamageCalculatorTest,BattleEngineTest` |
| Iterator & Riwayat Aksi (Undo / Redo / Log) | `mvn test -Dtest=ActionPlanTest,BattleLogTest` |

## 3. Menjalankan Game Interaktif

Pastikan proyek sudah dikompilasi (`mvn compile`), lalu jalankan dengan assertion aktif (`-ea`):

```bash
java -ea -cp target/classes com.dungeonarena.Main
```

### Alur Demo Singkat

1. **Room 1 – Training Hall**: Melawan `TrainingDummy` untuk mencoba serangan dasar, skill, undo rencana aksi, dan pengecekan riwayat/inventori.
2. **Room 2 – Crypt of Bones**: Melawan `Goblin` dan `SkeletonArcher`, mendapatkan loot, dan menguji efek racun (`PoisonArrowSkill`).
3. **Room 3 – Dragon's Lair (Boss)**: Melawan `EmberDragon` (lemah terhadap elemen `ICE` seperti `FrostBoltSkill`).

Tim pemain terdiri dari 3 Hero (**Borin** Knight, **Aria** Mage, **Lyra** Archer) dan 1 unit non-hero **Ironclad** (`SiegeMech`) yang tetap dapat masuk ke loop pertempuran secara polimorfis.

### Opsi Menu di Terminal

Saat giliran tiap unit, masukkan angka pilihan:

1. `Serang` — serangan dasar ke target pilihan.
2. `Skill` — menggunakan skill milik unit (dengan validasi mana/fuel dan cooldown).
3. `Item` — menggunakan item consumable dari inventori.
4. `Inventory` — melihat isi kantong loot dan opsi pengurutan (*rarity*, nama, nilai).
5. `Riwayat` — melihat log pertempuran.
6. `Batalkan rencana terakhir` — membatalkan aksi terakhir pada fase perencanaan (*undo*).

## 4. Skenario Demonstrasi Konsep Tambahan

Selain game utama, tersedia beberapa program demo mandiri untuk menguji fitur tertentu langsung dari terminal (pastikan `mvn compile` sudah dijalankan):

### a. Uji Checked Exception (`LevelLoadException`) dengan File Level Rusak

```bash
java -ea -cp target/classes com.dungeonarena.Main src/main/resources/levels/broken-level.txt
```

Program akan menampilkan pesan error terstruktur `[GAGAL MEMUAT LEVEL]` beserta penyebabnya tanpa stack trace mentah.

### b. Benchmark Performa Reflection API

Membandingkan 1.000.000 iterasi antara pemanggilan langsung (`skill.execute`), `Method.invoke` ter-cache, dan refleksi penuh per giliran:

```bash
java -cp target/classes com.dungeonarena.rule.ReflectionBenchmark
```

### c. Demonstrasi Assertion (`-ea` vs `-da`)

- Dengan assertion **aktif** (`-ea`), pelanggaran invarian langsung menghentikan program dengan `AssertionError`:
  ```bash
  java -ea -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
  ```
- Dengan assertion **nonaktif** (`-da`), pernyataan `assert` dilewati sehingga bug lolos diam-diam:
  ```bash
  java -da -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
  ```

### d. Demonstrasi JVM `Error` (`StackOverflowError`)

```bash
java -cp target/classes com.dungeonarena.examples.demo.ErrorDemo
```

## 5. Struktur Direktori

```text
dungeon-arena-engine/
├── pom.xml                          # Konfigurasi Maven, Java 17, JUnit 5, Mockito
├── src/
│   ├── main/
│   │   ├── java/com/dungeonarena/
│   │   │   ├── Main.java            # Entry point aplikasi terminal
│   │   │   ├── combat/              # Perhitungan damage & RNG terinjeksi
│   │   │   ├── core/                # BattleEngine, Room, LevelLoader, ActionPlan
│   │   │   ├── effect/              # StatusEffect, Buff, PoisonEffect
│   │   │   ├── entity/              # Combatant, Hero, SiegeMech, Enemy, Boss
│   │   │   ├── examples/            # Contoh negatif (badpractice) & demo (-ea/Error)
│   │   │   ├── exception/           # Hierarki GameException (checked & unchecked)
│   │   │   ├── item/                # LootBag<T>, wildcard, Comparator, Rarity
│   │   │   ├── log/                 # CombatLogger (console & file) & BattleLog
│   │   │   ├── rule/                # Enum, @SkillRule, SkillRegistry, ReflectionBenchmark
│   │   │   ├── skill/               # AttackAction & implementasi skill
│   │   │   └── ui/                  # ConsoleInput & ConsoleMenu
│   │   └── resources/levels/        # demo-level.txt & broken-level.txt
│   └── test/java/com/dungeonarena/  # 24 kelas pengujian JUnit 5 + Mockito (98 test)
└── docs/
    ├── uml/                         # Diagram PlantUML (.puml) dan gambar (.png)
    └── bukti/                       # Bukti eksekusi terminal, test, benchmark, & refactoring
```
