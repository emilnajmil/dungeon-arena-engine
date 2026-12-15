---
title: "Dungeon & Arena Tactical Engine: Implementasi Terpadu Pemrograman Berorientasi Objek Lanjut pada Java"
subtitle: "Esai Proyek Terpadu Ujian Akhir Semester"
author: "[Nama Mahasiswa] — [NIM]"
date: "2026"
lang: id
---

# Halaman Judul {.unnumbered}

| Keterangan | Isi |
|---|---|
| **Judul** | Dungeon & Arena Tactical Engine: Implementasi Terpadu Pemrograman Berorientasi Objek Lanjut pada Java |
| **Nama** | [Nama Lengkap Mahasiswa] |
| **NIM** | [Nomor Induk Mahasiswa] |
| **Kelas** | [Kelas] |
| **Mata Kuliah** | Pemrograman Berorientasi Objek Lanjut |
| **Dosen Pengampu** | [Nama Dosen Pengampu] |
| **Program Studi** | [Nama Program Studi] |
| **Universitas** | [Nama Universitas] |
| **Tahun** | 2026 |

\newpage

# Pendahuluan {.unnumbered}

**Dungeon & Arena Tactical Engine** adalah *core engine* permainan *turn-based dungeon crawler* berbasis teks/terminal yang dibangun menggunakan Java 17 untuk mendemonstrasikan integrasi menyeluruh konsep Pemrograman Berorientasi Objek (PBO) lanjut dalam satu arsitektur yang kohesif, modular, dan teruji. Tujuan utama perancangan *engine* ini bukan sekadar menyajikan permainan yang dapat dimainkan, melainkan menghadirkan wujud konkret dan dapat diverifikasi dari seluruh prinsip yang diujikan: pemodelan relasi antar-kelas beserta prinsip *Open/Closed Principle* (OCP) dan *Liskov Substitution Principle* (LSP), pengelolaan struktur data berbasis *array*, `ArrayList`, *generics*, *iterator*, dan *comparator*, pemanfaatan *enum*, *custom annotation*, dan *Reflection API* saat *runtime*, penanganan *exception* serta *assertion*, hingga *unit testing* dengan JUnit 5 dan Mockito untuk menjamin keamanan *refactoring*.

## 0.1 Gambaran Umum Game dan Alur Demo

Dalam versi demo interaktif yang dikembangkan, pemain memimpin sebuah tim taktis yang terdiri atas **tiga hero** (`Hero`) dan **satu unit wahana taktis** (`SiegeMech`) untuk menelusuri tiga ruangan *dungeon* secara berurutan. Setiap anggota tim memiliki peran, statistik dasar, perlengkapan, serta *skill* yang berbeda, sebagaimana dirangkum pada **Tabel 0.1**.

**Tabel 0.1** – Daftar anggota tim pemain pada konfigurasi awal (`core/GameFactory.java`)

| Nama | Kelas Java | Peran | HP / Sumber Daya | ATK (+Senjata) / DEF / SPD | Senjata Awal | Skill Awal |
|---|---|---|---|---|---|---|
| **Borin** | `Hero` (`HeroClass.KNIGHT`) | *Tank* garis depan | 120 HP / 30 MP | 14 (+6) / 6 / 8 | Iron Sword (`COMMON`, `PHYSICAL`) | `SlashSkill` |
| **Aria** | `Hero` (`HeroClass.MAGE`) | Penyihir elemen | 70 HP / 60 MP | 10 (+4) / 3 / 12 | Apprentice Staff (`UNCOMMON`, `FIRE`) | `FireballSkill`, `FrostBoltSkill` |
| **Lyra** | `Hero` (`HeroClass.ARCHER`) | Pemanah & *damage over time* | 85 HP / 45 MP | 13 (+5) / 4 / 15 | Hunter Bow (`UNCOMMON`, `PHYSICAL`) | `PoisonArrowSkill` |
| **Ironclad** | `SiegeMech` | Wahana taktis lapis baja | 150 HP / 40 Fuel | 16 / 6 (+4 *armor*) / 6 | — (unit mekanik) | `CannonBarrageSkill` (area) |

Selain anggota tim, pemain memulai sesi dengan sebuah kantong *inventory* generik (`LootBag<LootItem>`) berkapasitas 10 item yang berisi dua ramuan awal (*Healing Potion* dan *Minor Potion*). Berbeda dengan ketiga hero yang menggunakan *mana* (`ResourceType.MANA`), **Ironclad** mengonsumsi bahan bakar (`ResourceType.FUEL`) dan memiliki kemampuan serangan area (`TargetScope.ALL_ENEMIES`). Perbedaan ini sengaja dirancang untuk membuktikan bahwa abstraksi `Combatant` dan `AttackAction` mampu melayani unit hero maupun non-hero tanpa percabangan tipe di dalam *battle loop*.

Alur demo permainan dimuat dari berkas teks eksternal `src/main/resources/levels/demo-level.txt` oleh `LevelLoader`, lalu dijalankan secara berurutan oleh `GameSession.start()` melalui tiga ruangan dengan karakteristik berbeda (**Tabel 0.2**).

**Tabel 0.2** – Alur tiga ruangan pada demo interaktif (`levels/demo-level.txt`)

| Urutan | Nama Ruangan | Panjang Peta | Musuh & HP | Elemen Khusus / Loot | Kondisi Selesai |
|---|---|---|---|---|---|
| Ruangan 1 | **Training Hall** | 5 petak (`Tile[5]`) | `TrainingDummy` (999 HP) | HP *dummy* pulih penuh setiap awal ronde (contoh penerapan LSP yang benar) | Batas 3 ronde (`ROUND_LIMIT=3`) |
| Ruangan 2 | **Crypt of Bones** | 8 petak (`Tile[8]`) | `Goblin` (30 HP), `SkeletonArcher` (40 HP, kebal racun) | Jebakan `Spike Trap` di petak 3 (8 *damage* `PHYSICAL`); loot: *Frost Dagger* (`RARE`), *Minor Potion* (`COMMON`), *Rusty Sword* (`COMMON`) | Semua musuh kalah |
| Ruangan 3 | **Dragon's Lair** | 10 petak (`Tile[10]`) | `EmberDragon` (180 HP, *boss* 2 fase) | Lemah terhadap `ICE` (×1,5) dan tahan terhadap `FIRE` (×0,5) | *Boss* kalah |

Konfigurasi level yang mendefinisikan daftar kelas *skill* untuk registrasi refleksi, struktur ruangan, musuh, jebakan, dan loot ditunjukkan pada **Listing 0.1**.

**Listing 0.1** – `src/main/resources/levels/demo-level.txt`

```text
# Konfigurasi level demo Dungeon & Arena Tactical Engine
# Baris komentar diawali '#'
SKILLS;com.dungeonarena.skill.SlashSkill,com.dungeonarena.skill.FireballSkill,com.dungeonarena.skill.FrostBoltSkill,com.dungeonarena.skill.PoisonArrowSkill,com.dungeonarena.skill.CannonBarrageSkill
ROOM;Training Hall;5;ROUND_LIMIT=3
ENEMY;TrainingDummy;HP=999
ROOM;Crypt of Bones;8
ENEMY;Goblin;HP=30
ENEMY;SkeletonArcher;HP=40
TRAP;3;Spike Trap;8;PHYSICAL
LOOT;Weapon;Frost Dagger;RARE;1.2;120;6;ICE
LOOT;Potion;Minor Potion;COMMON;0.3;15;25
LOOT;Weapon;Rusty Sword;COMMON;3.5;10;2;PHYSICAL
ROOM;Dragon's Lair;10
ENEMY;EmberDragon;HP=180
```

Di dalam setiap ruangan, `BattleEngine` menjalankan siklus pertempuran bergiliran yang terdiri atas lima fase (`TurnPhase`):

1. **`START` (Awal Ronde)**: menurunkan *cooldown* (`int[]`), memproses *buff* serta *status effect* aktif, dan menghapus efek kedaluwarsa secara aman menggunakan `Iterator`.
2. **`PLANNING` (Perencanaan)**: pemain menyusun aksi untuk setiap anggota tim ke dalam `ActionPlan`. Pada fase ini pemain dapat memilih serangan dasar, *skill*, item, melihat serta mengurutkan *inventory*, menelusuri riwayat pertempuran maju-mundur (`BattleHistoryBrowser`), atau membatalkan rencana aksi terakhir (`ListIterator.previous()` diikuti `remove()`).
3. **`PLAYER_ACTION` (Aksi Pemain)**: mengeksekusi seluruh aksi terencana secara polimorfik melalui antarmuka `AttackAction.execute(BattleContext)`.
4. **`ENEMY_ACTION` (Aksi Musuh)**: musuh yang masih hidup menyerang anggota tim pemain berdasarkan strategi pemilihan target sederhana (HP terendah).
5. **`END` (Akhir Ronde)**: mengevaluasi kondisi menang/kalah atau batas ronde ruangan serta mencatat ringkasan ronde ke `BattleLog`.

Cuplikan keluaran terminal nyata saat permainan dimulai di Ruangan 1—yang sekaligus memperlihatkan validasi masukan tidak valid, pembatalan rencana aksi terakhir, dan eksekusi *skill* tim—ditampilkan di bawah ini (dikutip dari `docs/bukti/main-playthrough.txt`):

```text
[LOG] === Mulai sesi: load-level ===
[LOG] === Akhir sesi: load-level ===
====================================================
     DUNGEON & ARENA TACTICAL ENGINE (DEMO)         
====================================================

>>> Memasuki Ruangan 1: Training Hall (5 petak) <<<
[LOG] [Ronde 1 | Awal ronde] Sistem: Ronde 1 dimulai di Training Hall (0)

=== ROOM 1: Training Hall ===   Ronde 1
Musuh: Training Dummy [HP 999/999]  
Giliran Borin [HP 120/120 | MP 30/30]
1. Serang  2. Skill  3. Item  4. Inventory  5. Riwayat  6. Batalkan rencana terakhir
> [!] Input harus berupa angka. Coba lagi.
> Pilih skill (0 batal): 1. Slash (0 MP, CD 0)  
> Pilih target (0 batal): 1. Training Dummy [HP 999/999]  
> 
=== ROOM 1: Training Hall ===   Ronde 1
Musuh: Training Dummy [HP 999/999]  
Giliran Aria [HP 70/70 | MP 60/60]
1. Serang  2. Skill  3. Item  4. Inventory  5. Riwayat  6. Batalkan rencana terakhir
> [<] Rencana dibatalkan: Borin - Slash
```

## 0.2 Arsitektur Paket Proyek

Kode sumber utama proyek tersusun di bawah paket dasar `com.dungeonarena` (82 berkas sumber Java pada `src/main/java` dan 23 berkas uji pada `src/test/java`). Pemisahan paket dirancang berdasarkan tanggung jawab domain (*separation of concerns*) sehingga setiap bagian soal mudah ditelusuri langsung ke kelas implementasi dan kelas pengujiannya (**Tabel 0.3**).

**Tabel 0.3** – Struktur paket `com.dungeonarena` dan pemetaannya ke bagian esai

| Paket | Kelas / Antarmuka Utama | Tanggung Jawab Utama | Relevansi Esai |
|---|---|---|---|
| `com.dungeonarena` | `Main` | Titik masuk aplikasi terminal; memuat level dan menangani *exception* tingkat atas | Pendahuluan, Bagian 4 |
| `com.dungeonarena.core` | `GameFactory`, `GameSession`, `Room`, `Tile`, `TileType`, `Trap`, `BattleEngine`, `ActionPlan`, `PlannedAction`, `BattleContext`, `LevelLoader`, `LevelData` | Orkestrasi sesi, komposisi ruangan/petak/jebakan, *battle loop* OCP, perencanaan aksi (`ListIterator`), pemuatan berkas level, dan *composition root* | Bagian 1, 2, 4, 5 |
| `com.dungeonarena.entity` | `Combatant`, `AbstractCombatant`, `Hero`, `HeroClass`, `SiegeMech`, `Enemy`, `Goblin`, `SkeletonArcher`, `TrainingDummy`, `Boss`, `EmberDragon` | Hierarki entitas tempur, kontrak LSP, *cooldown* `int[]`, *buff* `ArrayList`, dan agregasi senjata | Bagian 1, 2, 4 |
| `com.dungeonarena.effect` | `StatusEffect`, `PoisonEffect`, `Buff` | Efek status berkelanjutan dan *buff* sementara yang dibersihkan dengan `Iterator` | Bagian 1, 2 |
| `com.dungeonarena.skill` | `AttackAction`, `AbstractSkill`, `SlashSkill`, `FireballSkill`, `FrostBoltSkill`, `PoisonArrowSkill`, `CannonBarrageSkill`, `ActionResult`, `TargetScope` | Abstraksi aksi tempur, perluasan *skill* sesuai OCP, dan penerapan `@SkillRule` | Bagian 1, 3 |
| `com.dungeonarena.combat` | `DamageCalculator`, `DamageResult`, `RandomGenerator`, `JavaRandomGenerator` | Perhitungan *damage*, *critical hit*, resistensi elemen, dan abstraksi RNG untuk *dependency injection* | Bagian 1, 5 |
| `com.dungeonarena.item` | `LootItem`, `Rarity`, `Weapon`, `Potion`, `LootBag<T>`, `ItemComparators` | *Generics* berbatas (`T extends LootItem`), *wildcard* PECS (`? extends`/`? super`), `Comparable`, dan `Comparator` multi-kriteria dengan *varargs* | Bagian 2, 5 |
| `com.dungeonarena.log` | `BattleLog`, `BattleEntry`, `BattleHistoryBrowser`, `CombatLogger`, `ConsoleCombatLogger`, `FileCombatLogger` | Pencatatan riwayat pertempuran, penelusuran maju-mundur (`ListIterator`), abstraksi *logger* (DI), dan *refactoring* `ArrayDeque` | Bagian 2, 5 |
| `com.dungeonarena.rule` | `DamageType`, `TurnPhase`, `ResourceType`, `SkillRule`, `SkillRegistry`, `SkillMetadata`, `ReflectionBenchmark` | *Enum* domain, *custom annotation* `@SkillRule`, registrasi & *cache* berbasis refleksi saat *startup*, serta *benchmark* performa refleksi | Bagian 3 |
| `com.dungeonarena.exception` | `GameException`, `InsufficientManaException`, `SkillOnCooldownException`, `InventoryFullException`, `LevelLoadException`, `InvalidMoveException` | Hierarki *checked exception* dan *unchecked exception* khusus domain permainan | Bagian 4 |
| `com.dungeonarena.ui` | `ConsoleInput`, `ConsoleMenu` | Validasi masukan terminal (`InputMismatchException`) dan *event handler* aksi menu konsol | Bagian 4, 5 |
| `com.dungeonarena.examples.badpractice` | `BadTrainingDummy` | Contoh negatif pelanggaran LSP (terisolasi, **tidak digunakan** oleh permainan utama) | Bagian 1 |
| `com.dungeonarena.examples.demo` | `AssertionDemo`, `ErrorDemo` | Program demonstrasi terpisah untuk `-ea`/`-da` dan `StackOverflowError` | Bagian 4 |

Sebagai titik masuk program, kelas `Main` (**Listing 0.2**) mendelegasikan seluruh perakitan dependensi kepada `GameFactory.createSession(...)` (*composition root*) agar komponen inti seperti `DamageCalculator`, `BattleLog`, dan `ConsoleInput` tetap menerima dependensinya lewat konstruktor dan mudah diuji secara terisolasi.

**Listing 0.2** – `src/main/java/com/dungeonarena/Main.java` (baris 17–56)

```java
public final class Main {

    private static final Path DEFAULT_LEVEL = Path.of("src/main/resources/levels/demo-level.txt");
    private static final Path TARGET_LEVEL = Path.of("target/classes/levels/demo-level.txt");

    private Main() {
        // Kelas utilitas titik masuk; tidak untuk diinstansiasi.
    }

    public static void main(String[] args) {
        Path levelPath = resolveLevelPath(args);
        try (Scanner scanner = new Scanner(System.in)) {
            GameSession session = GameFactory.createSession(levelPath, scanner, System.out);
            session.start();
        } catch (LevelLoadException ex) {
            System.err.println("[GAGAL MEMUAT LEVEL] " + ex.getMessage());
            if (ex.getCause() != null) {
                System.err.println("  Penyebab: " + ex.getCause().getClass().getSimpleName()
                        + " - " + ex.getCause().getMessage());
            }
        } catch (GameException ex) {
            System.err.println("[KESALAHAN GAME] " + ex.getMessage());
        }
    }

    private static Path resolveLevelPath(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) {
            return Path.of(args[0]);
        }
        if (Files.exists(DEFAULT_LEVEL)) {
            return DEFAULT_LEVEL;
        }
        return TARGET_LEVEL;
    }
}
```

## 0.3 Cara Menjalankan Proyek

Proyek dikelola dengan **Apache Maven** menggunakan target kompilasi **Java 17 (LTS)** (`maven.compiler.release = 17`) tanpa pustaka produksi eksternal. Dependensi eksternal hanya digunakan pada cakupan pengujian (`<scope>test</scope>`), yaitu **JUnit Jupiter 5.11.4** serta **Mockito 5.14.2** (`mockito-core` dan `mockito-junit-jupiter`), dengan **Maven Surefire Plugin 3.5.2** yang mengaktifkan *assertion* (`<enableAssertions>true</enableAssertions>`).

Perintah-perintah utama untuk mengompilasi, menguji, dan menjalankan proyek dari direktori akar repositori adalah sebagai berikut:

```bash
# 1. Membersihkan build lama, mengompilasi, dan menjalankan seluruh unit test
mvn clean test

# 2. Menjalankan game demo interaktif dengan assertion aktif (-ea)
java -ea -cp target/classes com.dungeonarena.Main

# 3. Menjalankan skenario kegagalan pemuatan level rusak (exception chaining)
java -ea -cp target/classes com.dungeonarena.Main src/main/resources/levels/broken-level.txt

# 4. Menjalankan demo pendukung untuk esai (assertion, error JVM, benchmark refleksi)
java -ea -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
java -da -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
java -cp target/classes com.dungeonarena.examples.demo.ErrorDemo
java -cp target/classes com.dungeonarena.rule.ReflectionBenchmark
```

Hasil eksekusi nyata perintah `mvn clean test` (dikutip dari `docs/bukti/mvn-test.txt`) mengonfirmasi bahwa seluruh 82 berkas kode sumber utama dan 23 kelas pengujian berhasil dikompilasi serta seluruh 93 pengujian unit lulus tanpa kegagalan:

```text
[INFO] Compiling 82 source files with javac [debug release 17] to target\classes
[INFO] Compiling 23 source files with javac [debug release 17] to target\test-classes
[INFO] --- surefire:3.5.2:test (default-test) @ dungeon-arena-engine ---
...
[INFO] Results:
[INFO] 
[INFO] Tests run: 93, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

\newpage
