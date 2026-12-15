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

<!-- PENDAHULUAN:MULAI -->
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
<!-- PENDAHULUAN:SELESAI -->

\newpage

<!-- BAGIAN-1:MULAI -->
# 1. Relasi Entitas Game, Abstraksi, OCP, dan LSP

Fondasi arsitektur **Dungeon & Arena Tactical Engine** bertumpu pada pemodelan relasi antar-kelas yang presisi serta penerapan prinsip desain berorientasi objek lanjut—khususnya abstraksi, *Open/Closed Principle* (OCP), dan *Liskov Substitution Principle* (LSP). Tanpa pemisahan batas kepemilikan objek yang tegas dan kontrak perilaku yang konsisten, penambahan ruangan, senjata, musuh, atau *skill* baru akan memicu efek domino yang merusak kode inti pertempuran. Bagian ini menguraikan desain kelas utama dalam notasi UML, pembedaan keempat jenis relasi struktural, perancangan lapisan abstraksi, bukti nyata penerapan OCP, serta studi kasus pelanggaran dan perbaikan LSP.

## 1.1 Diagram Kelas Utama: Visibilitas, Atribut Terderivasi, Multiplicity, dan Role Name

Struktur kelas inti permainan mencakup pengelolaan sesi (`GameSession`), ruangan beserta petak dan jebakan internal (`Room`, `Tile`, `Trap`), hierarki entitas tempur (`Combatant`, `AbstractCombatant`, `Hero`, `SiegeMech`, `Enemy`), perlengkapan (`Weapon`, `LootBag<T>`), pencatatan riwayat (`BattleLog`, `CombatLogger`), serta kalkulasi *damage* (`DamageCalculator`, `RandomGenerator`). Seluruh kelas dan relasinya divisualisasikan pada **Gambar 1.1**.

![Gambar 1.1 – Diagram Kelas Utama Dungeon & Arena Tactical Engine](01-class-overview.png)

Diagram pada **Gambar 1.1** menerapkan empat elemen notasi UML secara eksplisit agar kontrak desain dapat ditelusuri langsung ke kode sumber Java:

1. **Visibilitas Atribut dan Metode (`+`, `#`, `-`, `~`)**:
   - **Private (`-`)** digunakan sebagai bawaan enkapsulasi untuk detail internal yang tidak boleh diubah sembarangan dari luar maupun subkelas, misalnya `-statusEffects : List<StatusEffect>` pada `AbstractCombatant`, `-mana : int`, `-equippedWeapon : Weapon`, dan `-cooldowns : int[]` pada `Hero`, serta `-tiles : Tile[]` pada `Room`.
   - **Protected (`#`)** hanya diberikan pada anggota yang memang dirancang untuk diakses langsung oleh subkelas dalam hierarki pewarisan, seperti `#name`, `#maxHp`, `#currentHp`, `#baseAttack`, `#defense`, `#speed`, dan metode *hook* `#onDamaged(...)` pada `AbstractCombatant`. Dengan demikian, subkelas seperti `Hero` dapat menghitung serangan total langsung dari `#baseAttack`, sementara `TrainingDummy` dapat memanggil `heal(maxHp)` menggunakan `#maxHp` tanpa membuka atribut tersebut ke publik.
   - **Public (`+`)** digunakan untuk antarmuka kontrak yang dipanggil komponen lain, seperti `+takeDamage(...)`, `+equip(Weapon)`, `+performAttack(...)`, dan `+start()`.
   - **Package-private (`~`)** diterapkan secara sengaja pada konstruktor `~Tile(int, TileType)` dan `~Trap(int, String, int, DamageType)` di paket `com.dungeonarena.core` agar kedua kelas bagian *composition* tersebut hanya dapat diinstansiasi oleh `Room` dan tidak dapat dibuat secara liar dari luar paket.

2. **Atribut Terderivasi (`/`)**:
   Atribut terderivasi menandai nilai yang **dihitung secara dinamis** dari atribut lain, bukan disimpan sebagai *field* tersendiri, sehingga menghilangkan risiko ketidaksinkronan data (*stale state*). Proyek ini menerapkan empat atribut terderivasi utama:
   - `AbstractCombatant./isAlive : boolean` yang dihitung dari `currentHp > 0`.
   - `Hero./totalAttack : int` yang dihitung dari `baseAttack + weaponBonus + buffBonus`.
   - `Room./isCleared : boolean` yang bernilai `true` apabila seluruh musuh di ruangan sudah tumbang (`enemies.stream().noneMatch(Enemy::isAlive)`).
   - `LootBag./totalWeight : double` yang menjumlahkan bobot seluruh item di dalam kantong.

3. **Multiplicity dan Role Name**:
   *Multiplicity* menetapkan batas jumlah objek yang berpartisipasi pada tiap ujung relasi, sedangkan *role name* menjelaskan peran objek dalam relasi tersebut (dan lazimnya menjadi nama *field* di kode Java):
   - `GameSession` `1` ◆── `-rooms (1..*)` `Room`: satu sesi wajib memiliki minimal satu ruangan (ditegakkan di konstruktor `GameSession` dengan validasi `if (this.rooms.isEmpty())`).
   - `GameSession` `1` ◇── `-party (1..3)` `Hero` dan `-mech (0..1)` `SiegeMech`: tim beranggotakan 1 hingga 3 hero, sedangkan wahana taktis bersifat opsional (`0..1`).
   - `Room` `1` ◆── `-tiles (1..*)` `Tile` dan `-traps (0..*)` `Trap`: setiap ruangan memiliki minimal satu petak, tetapi boleh tidak memiliki jebakan (misalnya Ruangan 1 *Training Hall* memiliki 0 jebakan).
   - `Hero` `0..1` ◇── `-equippedWeapon (0..1)` `Weapon`: satu hero paling banyak memegang satu senjata pada satu waktu, dan sebuah senjata tidak harus sedang dipakai hero (bisa berada di `LootBag`).
   - `Hero` (`attacker 1`) → `-currentTarget (0..1)` `Combatant`: hero sebagai penyerang dapat mengunci satu target atau belum memiliki target (`null`).

Penerapan visibilitas `#`, `-`, `+`, atribut terderivasi `/isAlive`, dan metode *template* `final` pada `AbstractCombatant` ditunjukkan pada **Listing 1.1**.

**Listing 1.1** – `entity/AbstractCombatant.java` (potongan baris 21–64, 124–128)

```java
public abstract class AbstractCombatant implements Combatant {

    protected final String name;
    protected final int maxHp;
    protected int currentHp;
    protected final int baseAttack;
    protected final int defense;
    protected final int speed;
    private final List<StatusEffect> statusEffects = new ArrayList<>();

    // ... konstruktor validasi statistik ...

    @Override
    public final int takeDamage(int amount, DamageType type) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage tidak boleh negatif: " + amount);
        }
        int effective = Math.min(amount, currentHp);
        currentHp -= effective;
        assert currentHp >= 0 && currentHp <= maxHp : "HP keluar batas: " + currentHp;
        onDamaged(effective, type);
        return effective;
    }

    // ...

    /** Atribut terderivasi {@code /isAlive}. */
    @Override
    public boolean isAlive() {
        return currentHp > 0;
    }
}
```

## 1.2 Composition vs. Aggregation vs. Association vs. Dependency

Dalam pemodelan PBO, memilih jenis relasi yang tepat menentukan kekuatan keterikatan (*coupling*) dan siklus hidup (*lifecycle*) antar-objek. **Tabel 1.1** merangkum perbedaan keempat jenis relasi utama—beserta pewarisan (*generalization*/*realization*) sebagai pembanding—yang diterapkan pada *Dungeon & Arena Tactical Engine*.

**Tabel 1.1** – Perbandingan jenis relasi UML, notasi, contoh di game, dan siklus hidup objek

| Jenis Relasi | Notasi UML | Contoh di Game | Multiplicity & Role | Siklus Hidup & Kepemilikan |
|---|---|---|---|---|
| **Composition** | Belah ketupat penuh (`◆──`) | `Room` ◆── `Tile[]`, `Room` ◆── `Trap`, `GameSession` ◆── `Room`, `GameSession` ◆── `BattleLog` | `1` ◆── `-tiles 1..*`; `1` ◆── `-traps 0..*`; `1` ◆── `-rooms 1..*`; `1` ◆── `-battleLog 1` | Kepemilikan eksklusif (*strong whole–part*). Bagian dibuat oleh pemilik dan ikut musnah saat pemilik dihancurkan (`Room.destroy()`, `GameSession.cleanupSession()`). |
| **Aggregation** | Belah ketupat kosong (`◇──`) | `Hero` ◇── `Weapon`, `GameSession` ◇── `Hero`, `GameSession` ◇── `SiegeMech`, `Room` ◇── `Enemy` | `0..1` ◇── `-equippedWeapon 0..1`; `1` ◇── `-party 1..3`; `1` ◇── `-enemies 1..*` | Kepemilikan longgar (*weak whole–part*). Bagian dibuat di luar pemilik dan tetap hidup meski pemilik tumbang, dilepas, atau berakhir. |
| **Association** | Garis panah penuh (`──>`) | `Hero` → `Combatant` (`currentTarget`), `DamageCalculator` → `RandomGenerator`, `BattleLog` → `CombatLogger` | `attacker 1` → `-currentTarget 0..1`; `1` → `-rng 1`; `1` → `-logger 1` | Hubungan struktural persisten berupa referensi *field* tanpa makna bagian–keseluruhan. Kedua objek memiliki siklus hidup independen. |
| **Dependency** | Garis putus-putus panah (`..>`) | `Hero` `..>` `DamageCalculator` pada `performAttack(...)` | Tidak ada multiplicity (bukan *field*) | Keterikatan sementara (*uses-a*) hanya selama eksekusi metode; objek diterima sebagai parameter dan tidak disimpan sebagai atribut. |

Implementasi *composition* secara tegas terlihat pada kelas `Room` (**Listing 1.2**). Array `Tile[]` diinstansiasi langsung di dalam konstruktor `Room`, objek `Trap` hanya dibuat melalui metode pabrik internal `addTrap(...)` (karena konstruktor `Tile` dan `Trap` bersifat *package-private*), `getTiles()` mengembalikan salinan defensif (`Arrays.copyOf`) agar referensi array internal tidak bocor, dan metode `destroy()` mengosongkan seluruh referensi `tiles` serta `traps` ketika sesi berakhir di blok `finally` milik `GameSession.start()`. Sebaliknya, pada kelas yang sama, `addEnemy(Enemy)` menerima objek musuh yang dibuat di luar ruangan sehingga merupakan *aggregation*.

**Listing 1.2** – `core/Room.java` (potongan baris 25–34, 50–125)

```java
public class Room {

    private final String name;
    private final int roundLimit;
    private Tile[] tiles;
    private final List<Trap> traps = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<LootItem> loot = new ArrayList<>();
    private boolean destroyed;

    public Room(String name, int tileLength, int roundLimit) {
        if (tileLength <= 0) {
            throw new IllegalArgumentException("Panjang ruangan harus > 0: " + tileLength);
        }
        // ... validasi roundLimit & name ...
        this.tiles = new Tile[tileLength];
        for (int i = 0; i < tileLength; i++) {
            this.tiles[i] = new Tile(i, TileType.FLOOR);
        }
    }

    public Trap addTrap(int position, String trapName, int damage, DamageType damageType) {
        ensureActive();
        if (position < 0 || position >= tiles.length) {
            throw new IllegalArgumentException("Posisi jebakan di luar ruangan: " + position);
        }
        Trap trap = new Trap(position, trapName, damage, damageType);
        traps.add(trap);
        tiles[position].setType(TileType.TRAP);
        return trap;
    }

    public void addEnemy(Enemy enemy) {
        ensureActive();
        enemies.add(Objects.requireNonNull(enemy, "enemy"));
    }

    public void destroy() {
        if (tiles != null) {
            Arrays.fill(tiles, null);
            tiles = null;
        }
        traps.clear();
        destroyed = true;
    }

    /** Atribut terderivasi {@code /isCleared}: true jika semua musuh tumbang. */
    public boolean isCleared() {
        return enemies.stream().noneMatch(Enemy::isAlive);
    }

    public Tile[] getTiles() {
        return tiles == null ? new Tile[0] : Arrays.copyOf(tiles, tiles.length);
    }
}
```

Perbedaan *aggregation*, *association*, dan *dependency* tergambar jelas dalam satu kelas yang sama pada `Hero` (**Listing 1.3**):

- **Aggregation (`Hero` ◇── `Weapon`)**: senjata (`Weapon`) dibuat di luar `Hero` (misalnya oleh `GameFactory` atau `LevelLoader`). Ketika `equip(Weapon)` dipanggil untuk mengganti senjata, senjata lama tidak dihancurkan melainkan dikembalikan (`return previous`) agar dapat disimpan kembali ke `LootBag`. Begitu pula jika `Hero` tumbang (`currentHp == 0`), objek `Weapon` tetap eksis dan dapat diambil atau dipakai hero lain.
- **Association (`Hero` → `Combatant`)**: `Hero` menyimpan referensi `private Combatant currentTarget` melalui `setCurrentTarget(Combatant)`. Relasi ini persisten antar-panggilan selama fase permainan, tetapi `Hero` tidak "memiliki" musuh secara struktural.
- **Dependency (`Hero` `..>` `DamageCalculator`)**: pada `performAttack(Combatant target, AttackAction action, DamageCalculator calculator)`, `DamageCalculator` hanya hadir sebagai parameter metode. `Hero` tidak menyimpan `DamageCalculator` sebagai *field*, sehingga perubahan implementasi kalkulator atau penggantiannya dengan *mock* saat pengujian tidak mengubah struktur internal `Hero`.

**Listing 1.3** – `entity/Hero.java` (potongan baris 39–43, 71–99, 167–177)

```java
    private Weapon equippedWeapon;
    // ...
    private Combatant currentTarget;

    /** Memasang senjata baru (aggregation); mengembalikan senjata lama yang tetap utuh. */
    public Weapon equip(Weapon weapon) {
        Weapon previous = equippedWeapon;
        equippedWeapon = Objects.requireNonNull(weapon, "weapon");
        return previous;
    }

    /** Atribut terderivasi {@code /totalAttack} = serangan dasar + senjata + buff aktif. */
    public int getTotalAttack() {
        int weaponBonus = equippedWeapon != null ? equippedWeapon.getAttackBonus() : 0;
        int buffBonus = buffs.stream().mapToInt(Buff::getAttackBonus).sum();
        return baseAttack + weaponBonus + buffBonus;
    }

    /** Menyimpan target pilihan pemain (association). */
    public void setCurrentTarget(Combatant target) {
        if (target != null && !target.isAlive()) {
            throw new InvalidMoveException("Target " + target.getName() + " sudah tumbang");
        }
        currentTarget = target;
    }

    /** Dependency: DamageCalculator hanya menjadi parameter, tidak disimpan sebagai field. */
    public DamageResult performAttack(Combatant target, AttackAction action, DamageCalculator calculator) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(calculator, "calculator");
        if (!target.isAlive()) {
            throw new InvalidMoveException("Target " + target.getName() + " sudah tumbang");
        }
        DamageResult result = calculator.calculate(this, getTotalAttack(), target, action);
        target.takeDamage(result.amount(), result.type());
        return result;
    }
```

**Skenario Nyata Permainan (Composition vs. Aggregation):**
1. **Composition (`Room` → `Tile` dan `Trap`)**: Saat tim memasuki Ruangan 2 (*Crypt of Bones*, 8 petak), jebakan internal `Spike Trap` di petak 3 aktif dan melukai Borin (`[LOG] [Ronde 4 | Awal ronde] Spike Trap: Borin menginjak Spike Trap di petak 3 (-8 HP)`). Begitu sesi berakhir, blok `finally` pada `GameSession.start()` memanggil `cleanupSession()`, yang mengeksekusi `room.destroy()` pada setiap ruangan sehingga `tiles` dikosongkan (`getTileCount() == 0`), `traps` dihapus, dan `battleLog.close()` menutup sesi log. Tidak ada `Tile` maupun `Trap` yang tersisa di luar ruangan (diverifikasi otomatis oleh `core/RoomTest.java`).
2. **Aggregation (`Hero` → `Weapon`)**: Setelah mengalahkan musuh di *Crypt of Bones*, tim memperoleh *Frost Dagger* (`RARE`, +6 ATK). Pada Ronde 2 di *Dragon's Lair*, pemain memasangkan *Frost Dagger* ke Borin. Berikut keluaran terminal nyata dari `docs/bukti/main-playthrough.txt` (baris 225–226):

```text
> [+] Borin memasang Frost Dagger (Total Attack: 20)
    Senjata lama (Iron Sword) dikembalikan ke LootBag.
```

Terlihat bahwa *Iron Sword* tidak ikut musnah saat dilepas dari Borin, melainkan tetap utuh di dalam `LootBag`. Begitu pula bila Borin tumbang (`HP = 0`), *Frost Dagger* tetap eksis sebagai objek mandiri (diverifikasi oleh `HeroTest` skenario T11).

## 1.3 Abstraksi: `Combatant`, `AbstractCombatant`, dan `AttackAction`

Abstraksi bertujuan memisahkan **apa** yang dapat dilakukan suatu entitas (*kontrak publik*) dari **bagaimana** entitas tersebut melakukannya (*detail implementasi*). Pada *engine* ini, abstraksi dibangun dalam dua lapis yang saling melengkapi—**antarmuka (*interface*)** untuk kontrak murni dan **kelas abstrak (*abstract class*)** untuk berbagi perilaku umum serta menjaga invarian.

### Lapisan 1: Entitas Tempur (`Combatant` dan `AbstractCombatant`)
Antarmuka `Combatant` (**Listing 1.4**) mendefinisikan operasi minimal yang dibutuhkan mesin pertempuran agar dapat memperlakukan `Hero`, `SiegeMech`, `Goblin`, `SkeletonArcher`, `TrainingDummy`, hingga boss `EmberDragon` secara seragam.

**Listing 1.4** – `entity/Combatant.java` (potongan baris 19–61)

```java
public interface Combatant {

    String getName();
    int getCurrentHp();
    int getMaxHp();
    boolean isAlive();
    int getDefense();
    int getSpeed();

    int takeDamage(int amount, DamageType type);
    void applyStatus(StatusEffect effect);
    double resistanceTo(DamageType type);
    void onRoundStart();
}
```

Di bawah `Combatant`, kelas abstrak `AbstractCombatant` (**Listing 1.1**) menyimpan atribut bersama (`name`, `maxHp`, `currentHp`, `baseAttack`, `defense`, `speed`, `statusEffects`) serta menyediakan implementasi standar `applyStatus`, `onRoundStart`, dan metode `final takeDamage`. Pemilihan kombinasi *interface* + *abstract class* memiliki alasan teknis yang kuat:
- Komponen klien seperti `BattleEngine` dan `DamageCalculator` hanya bergantung pada `Combatant`, bukan kelas konkret, sehingga mudah diganti dengan *mock* atau entitas baru.
- `AbstractCombatant` menghilangkan duplikasi kode manajemen HP dan *status effect*, sekaligus mengunci `takeDamage` sebagai `final` agar subkelas tidak secara tidak sengaja melanggar invarian `0 <= currentHp <= maxHp`—tetap menyediakan *hook* `protected void onDamaged(...)` untuk kebutuhan khusus seperti pergantian fase pada `EmberDragon`.
- Unit non-hero seperti `SiegeMech` ("Ironclad") tetap mewarisi `AbstractCombatant` meskipun menggunakan bahan bakar (`fuel`) alih-alih `mana`, membuktikan bahwa abstraksi entitas tempur tidak terikat pada konsep hero semata.

### Lapisan 2: Aksi Tempur (`AttackAction` dan `AbstractSkill`)
Untuk aksi serangan, antarmuka `AttackAction` menjadi kontrak tunggal bagi serangan dasar (`BasicStrikeAction`) maupun seluruh *skill* konkret (`SlashSkill`, `FireballSkill`, `FrostBoltSkill`, `PoisonArrowSkill`, dan `CannonBarrageSkill`). Kelas abstrak `AbstractSkill` (**Listing 1.5**) menerapkan pola *Template Method*: alur utama `execute(BattleContext)`—mulai dari resolusi target (`SINGLE` atau `ALL_ENEMIES`), pemanggilan `DamageCalculator`, pengurangan HP target, hingga pencatatan log—dikelola di satu tempat, sementara subkelas cukup menyediakan anotasi `@SkillRule`, nilai `getBasePower()`, dan secara opsional menimpa *hook* `onHit(...)` untuk efek tambahan seperti racun.

**Listing 1.5** – `skill/AttackAction.java` (baris 12–48) dan `skill/AbstractSkill.java` (potongan baris 66–100)

```java
// skill/AttackAction.java
public interface AttackAction {
    String getName();
    DamageType getDamageType();
    int getBasePower();
    TargetScope getTargetScope();
    default int getResourceCost() { return 0; }
    default int getCooldownTurns() { return 0; }
    default ResourceType getResourceType() { return ResourceType.MANA; }
    ActionResult execute(BattleContext context);
}

// skill/AbstractSkill.java (potongan)
    @Override
    public ActionResult execute(BattleContext context) {
        Objects.requireNonNull(context, "context");
        Combatant actor = context.getActor();
        List<Combatant> resolvedTargets = resolveTargets(context);
        int attackPower = (actor instanceof AbstractCombatant combatant) ? combatant.getAttackPower() : 0;

        List<DamageResult> results = new ArrayList<>();
        int totalReduced = 0;
        StringBuilder summary = new StringBuilder();

        for (Combatant target : resolvedTargets) {
            DamageResult damage = context.getCalculator().calculate(actor, attackPower, target, this);
            int reduced = target.takeDamage(damage.amount(), damage.type());
            results.add(damage);
            totalReduced += reduced;
            onHit(actor, target, damage, context);

            String line = formatHitMessage(actor, target, damage);
            context.log(line);
            if (!summary.isEmpty()) {
                summary.append("; ");
            }
            summary.append(line);
        }

        return new ActionResult(actor.getName(), getName(), results, totalReduced, summary.toString());
    }

    protected void onHit(Combatant actor, Combatant target, DamageResult result, BattleContext context) {
        // Bawaan: tidak ada efek tambahan.
    }
```

## 1.4 Open/Closed Principle (OCP): Menambah `PoisonArrowSkill` Tanpa Mengubah `BattleEngine`

*Open/Closed Principle* (OCP) menyatakan bahwa entitas perangkat lunak harus **terbuka untuk perluasan (*open for extension*)**, tetapi **tertutup untuk modifikasi (*closed for modification*)**. Dalam game *turn-based*, pelanggaran OCP paling umum terjadi ketika *battle loop* penuh dengan percabangan `if (skill instanceof FireballSkill)` atau `switch (skillName)`—sehingga setiap penambahan satu *skill* atau musuh baru memaksa pengembang menyunting kelas inti dan berisiko memunculkan *bug* regresi pada fitur lama.

**Gambar 1.2** memperlihatkan bagaimana `BattleEngine` dipisahkan sepenuhnya dari kelas *skill* konkret melalui antarmuka `AttackAction` dan hierarki `AbstractSkill`.

![Gambar 1.2 – Hierarki Skill, @SkillRule, dan BattleEngine (OCP)](02-skill-hierarchy.png)

Pada **Listing 1.6**, metode `executePlan` dan `executeAction` di dalam `BattleEngine` tidak pernah memeriksa tipe konkret aksi maupun musuh. Loop pertempuran cukup menyiapkan `BattleContext` dan memanggil `planned.action().execute(context)` secara polimorfik.

**Listing 1.6** – `core/BattleEngine.java` (potongan baris 85–117)

```java
    public void executePlan(ActionPlan plan, int round) {
        Objects.requireNonNull(plan, "plan");
        for (PlannedAction planned : plan.getAll()) {
            executeAction(planned, round);
        }
    }

    public Optional<ActionResult> executeAction(PlannedAction planned, int round) {
        Objects.requireNonNull(planned, "planned");
        Combatant actor = planned.actor();
        if (!actor.isAlive()) {
            return Optional.empty();
        }
        List<Combatant> aliveTargets = planned.targets().stream()
                .filter(Combatant::isAlive)
                .toList();
        if (aliveTargets.isEmpty()) {
            return Optional.empty();
        }

        BattleContext context = new BattleContext(actor, aliveTargets, calculator);
        ActionResult result = planned.action().execute(context);
        battleLog.record(round, TurnPhase.PLAYER_ACTION, result.actorName(),
                result.summary(), result.totalHpReduced());
        return Optional.of(result);
    }
```

Sebagai pembuktian nyata OCP, `PoisonArrowSkill` (**Listing 1.7**) ditambahkan pada *commit* terpisah (`f8e76fe`) setelah *battle engine* dan *skill* lain (`SlashSkill`, `FireballSkill`, `FrostBoltSkill`, `CannonBarrageSkill`) selesai dibangun. Kelas ini cukup mewarisi `AbstractSkill`, mendeklarasikan `@SkillRule`, serta menimpa `onHit(...)` untuk menempelkan `PoisonEffect(5, 3)` ke target.

**Listing 1.7** – `skill/PoisonArrowSkill.java` (baris 20–44)

```java
@SkillRule(
        displayName = "Poison Arrow",
        manaCost = 10,
        cooldownTurns = 2,
        damageType = DamageType.POISON
)
public class PoisonArrowSkill extends AbstractSkill {

    private static final int POISON_DAMAGE_PER_TURN = 5;
    private static final int POISON_DURATION_TURNS = 3;

    private final int basePower = 10;

    @Override
    public int getBasePower() {
        return basePower;
    }

    @Override
    protected void onHit(Combatant actor, Combatant target, DamageResult result, BattleContext context) {
        target.applyStatus(new PoisonEffect(POISON_DAMAGE_PER_TURN, POISON_DURATION_TURNS));
        context.log(String.format("  -> %s terkena efek Racun (%d damage/ronde selama %d ronde).",
                target.getName(), POISON_DAMAGE_PER_TURN, POISON_DURATION_TURNS));
    }
}
```

Bukti riwayat repositori nyata dari `docs/bukti/ocp-diff.txt` memperlihatkan bahwa penambahan `PoisonArrowSkill` hanya menyentuh 3 berkas (kelas *skill* baru, satu baris registrasi di `demo-level.txt`, dan kelas uji `PoisonArrowSkillTest.java`), dengan **0 baris perubahan** pada `BattleEngine.java` maupun kelas *skill* lainnya:

```text
$ git show --stat f8e76fe
commit f8e76feff5e0d7cc87360c98e6c6882c9ab66d52
Author: emilnajmil <najmil.afthan@gmail.com>
Date:   Tue Dec 15 02:54:56 2026 +0700

    feat(fase-8): tambah PoisonArrowSkill sebagai bukti OCP

 .../com/dungeonarena/skill/PoisonArrowSkill.java   |  44 +++++++
 src/main/resources/levels/demo-level.txt           |   2 +-
 .../dungeonarena/skill/PoisonArrowSkillTest.java   | 139 +++++++++++++++++++++
 3 files changed, 184 insertions(+), 1 deletion(-)
```

Hal serupa juga berlaku bila ingin menambahkan musuh baru (misalnya `IceGolem extends Enemy`) atau *skill* area baru: selama kelas baru memenuhi kontrak `Combatant` atau `AttackAction`, `BattleEngine` langsung mampu menjalankannya tanpa perlu dikompilasi ulang atau dimodifikasi.

## 1.5 Liskov Substitution Principle (LSP): Pelanggaran `BadTrainingDummy` dan Perbaikan `TrainingDummy`

*Liskov Substitution Principle* (LSP) mensyaratkan bahwa setiap objek dari subtipe `S` harus dapat menggantikan objek dari supertipe `T` di mana pun `T` digunakan, **tanpa mengubah kebenaran program** (tidak memperkuat prekondisi, tidak melemahkan pascakondisi, tidak melanggar invarian, dan tidak melempar *exception* tak terduga di luar kontrak). Apabila OCP adalah fondasi polimorfisme, maka LSP adalah penjaga agar polimorfisme tersebut aman.

Pada antarmuka `Combatant`, kontrak perilaku ditetapkan secara tegas di Javadoc:
1. `takeDamage(int amount, DamageType type)`: prekondisi `amount >= 0`; pascakondisi `0 <= getCurrentHp() <= getMaxHp()` (HP tidak pernah negatif).
2. `applyStatus(StatusEffect effect)`: efek status **selalu diterima** tanpa melempar *exception* (kekebalan diwujudkan melalui `resistanceTo(...)`, bukan penolakan paksa).
3. `isAlive()` selalu konsisten dengan `getCurrentHp() > 0`.

**Gambar 1.3** membandingkan implementasi yang melanggar LSP (`BadTrainingDummy`), perbaikan yang mematuhi LSP (`TrainingDummy` dan `SkeletonArcher`), serta alternatif desain berbasis *Interface Segregation Principle* (ISP).

![Gambar 1.3 – Perbandingan LSP: BadTrainingDummy vs TrainingDummy dan Alternatif ISP](06-lsp-before-after.png)

### Contoh Pelanggaran LSP (`examples.badpractice.BadTrainingDummy`)
Untuk mendemonstrasikan dampak pelanggaran LSP secara konkret tanpa mencemari kode game utama, proyek ini menyediakan kelas terisolasi `BadTrainingDummy` di paket `com.dungeonarena.examples.badpractice` (**Listing 1.8**). Karena `AbstractCombatant.takeDamage` dikunci sebagai `final`, `BadTrainingDummy` mengimplementasikan `Combatant` secara langsung lalu melakukan dua pelanggaran serius:
- **`applyStatus` melempar `UnsupportedOperationException`**: padahal `PoisonArrowSkill.onHit(...)` mengandalkan kontrak `Combatant` bahwa `target.applyStatus(...)` selalu aman dipanggil. Akibatnya, kode klien yang sepenuhnya valid untuk seluruh `Combatant` lain mendadak *crash* ketika targetnya adalah `BadTrainingDummy`.
- **`takeDamage` melemahkan pascakondisi HP**: pengurangan `currentHp -= amount` tanpa *clamping* ke 0 membuat HP dapat bernilai negatif (`-70`), merusak asumsi kalkulasi statistik dan tampilan antarmuka.

**Listing 1.8** – `examples/badpractice/BadTrainingDummy.java` (potongan baris 23–55)

```java
public class BadTrainingDummy implements Combatant {

    private static final String NAME = "Bad Training Dummy";
    private final int maxHp;
    private int currentHp;

    public BadTrainingDummy(int maxHp) {
        this.maxHp = maxHp;
        this.currentHp = maxHp;
    }

    /** PELANGGARAN LSP: HP bisa menjadi negatif saat damage melebihi HP tersisa. */
    @Override
    public int takeDamage(int amount, DamageType type) {
        currentHp -= amount;
        return amount;
    }

    /** PELANGGARAN LSP: melempar UnsupportedOperationException sehingga klien crash. */
    @Override
    public void applyStatus(StatusEffect effect) {
        throw new UnsupportedOperationException("Dummy tidak bisa diracun");
    }
    // ... getter standar Combatant ...
}
```

Dampak pelanggaran ini dibuktikan melalui pengujian berlabel `@Tag("contoh-pelanggaran")` pada `BadTrainingDummyTest` (**Listing 1.9**). Pengujian tersebut menyubstitusikan `BadTrainingDummy` ke tipe `Combatant` lalu mengeksekusi `PoisonArrowSkill.execute(context)`, yang terbukti langsung *crash* dengan `UnsupportedOperationException`.

**Listing 1.9** – `examples/badpractice/BadTrainingDummyTest.java` (potongan baris 51–77)

```java
    @Test
    @DisplayName("T34 (dampak ke skill): PoisonArrowSkill crash saat menyerang BadTrainingDummy")
    void execute_whenPoisonArrowTargetsBadTrainingDummy_crashesWithUnsupportedOperationException() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 13, 4, 15, 45);
        Combatant badDummy = new BadTrainingDummy(100);
        PoisonArrowSkill poisonArrow = new PoisonArrowSkill();
        BattleContext context = new BattleContext(lyra, badDummy, new DamageCalculator(rng));

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> poisonArrow.execute(context));
    }

    @Test
    @DisplayName("T34 (kontrak HP): takeDamage melebihi HP pada BadTrainingDummy membuat HP negatif")
    void takeDamage_whenAmountExceedsHp_violatesNonNegativeHpPostcondition() {
        // Arrange
        Combatant badDummy = new BadTrainingDummy(50);

        // Act
        badDummy.takeDamage(120, DamageType.PHYSICAL);

        // Assert
        assertTrue(badDummy.getCurrentHp() < 0);
        assertEquals(-70, badDummy.getCurrentHp());
    }
```

Eksekusi nyata `mvn test -Dtest=BadTrainingDummyTest` (dikutip dari `docs/bukti/lsp-crash.txt`) mengonfirmasi bahwa ketiga bukti pelanggaran LSP terpicu sesuai prediksi:

```text
[INFO] Running com.dungeonarena.examples.badpractice.BadTrainingDummyTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in BadTrainingDummyTest
[INFO] BUILD SUCCESS
```

### Perbaikan LSP (`TrainingDummy` dan `SkeletonArcher`) serta Alternatif ISP
Untuk memperbaiki pelanggaran tersebut, kelas `TrainingDummy` yang benar (**Listing 1.10**) mewarisi `Enemy` (subkelas `AbstractCombatant`) dan mematuhi seluruh kontrak `Combatant`:
1. `takeDamage` diwarisi langsung dari `AbstractCombatant` sehingga HP tidak pernah negatif dan `isAlive()` tetap konsisten.
2. `applyStatus` diterima secara normal tanpa melempar *exception*.
3. Perilaku khas boneka latihan—yakni kembali pulih penuh setiap ronde—diletakkan pada *hook* `onRoundStart()` yang memang disediakan kontrak (`heal(maxHp)` diikuti `super.onRoundStart()`), sehingga efek racun tetap berjalan dengan benar.
4. Kebutuhan desain agar *Training Dummy* "tidak perlu dikalahkan untuk menyelesaikan ruangan" dipindahkan ke tanggung jawab `Room` melalui `roundLimit = 3` (`ROUND_LIMIT=3` pada `demo-level.txt`), bukan dengan mengakali perilaku HP.
5. Untuk musuh yang memang kebal terhadap racun, `SkeletonArcher` (**Listing 1.10**) tetap menerima `applyStatus(...)` dan mewujudkan kekebalan lewat `resistanceTo(DamageType.POISON) == 0.0`.

**Listing 1.10** – `entity/TrainingDummy.java` (baris 13–31) dan `entity/SkeletonArcher.java` (baris 10–27)

```java
// entity/TrainingDummy.java
public class TrainingDummy extends Enemy {

    private static final String NAME = "Training Dummy";
    private static final int ATTACK = 0;
    private static final int DEFENSE = 0;
    private static final int SPEED = 0;

    public TrainingDummy(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED);
    }

    /** Pulih penuh dulu, lalu efek status (misalnya racun) tetap bekerja seperti biasa. */
    @Override
    public void onRoundStart() {
        heal(maxHp);
        super.onRoundStart();
    }
}

// entity/SkeletonArcher.java
public class SkeletonArcher extends Enemy {

    private static final String NAME = "Skeleton Archer";
    private static final int ATTACK = 10;
    private static final int DEFENSE = 1;
    private static final int SPEED = 14;
    private static final double POISON_IMMUNE = 0.0;

    public SkeletonArcher(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED);
    }

    @Override
    public double resistanceTo(DamageType type) {
        return type == DamageType.POISON ? POISON_IMMUNE : super.resistanceTo(type);
    }
}
```

Perilaku `TrainingDummy` yang mematuhi LSP terlihat langsung pada keluaran permainan nyata di *Training Hall* (`docs/bukti/main-playthrough.txt`, baris 49–57 dan 116–117): pada Ronde 1 seluruh tim menghasilkan total 116 *damage* ke `Training Dummy`, namun pada awal Ronde 2 `onRoundStart()` memulihkan HP menjadi `999/999`, lalu ruangan selesai secara wajar pada akhir Ronde 3:

```text
[LOG] [Ronde 1 | Aksi pemain] Borin: Borin menyerang Training Dummy: 30 damage Fisik (CRITICAL!) (30)
[LOG] [Ronde 1 | Aksi pemain] Aria: Aria menggunakan Fireball ke Training Dummy: 34 damage Api (magis) (34)
[LOG] [Ronde 1 | Aksi pemain] Lyra: Lyra menyerang Training Dummy: 18 damage Fisik (18)
[LOG] [Ronde 1 | Aksi pemain] Ironclad: Ironclad menggunakan Cannon Barrage ke Training Dummy: 34 damage Api (magis) (34)
[LOG] [Ronde 1 | Akhir ronde] Sistem: Ronde 1 berakhir (0)
[LOG] [Ronde 2 | Awal ronde] Sistem: Ronde 2 dimulai di Training Hall (0)

=== ROOM 1: Training Hall ===   Ronde 2
Musuh: Training Dummy [HP 999/999]
...
[LOG] [Ronde 3 | Akhir ronde] Sistem: Ruangan Training Hall selesai pada ronde 3 (0)
>>> Ruangan Training Hall berhasil diselesaikan! <<<
```

Kepatuhan substitusi seluruh enam subtipe `Combatant` (`Goblin`, `SkeletonArcher`, `TrainingDummy`, `EmberDragon`, `Hero`, `SiegeMech`) juga diverifikasi secara otomatis lewat `@ParameterizedTest` pada `entity/LspSubstitutionTest.java` (T33).

**Alternatif Desain — Interface Segregation Principle (ISP):**
Apabila di masa depan *engine* benar-benar membutuhkan objek lingkungan yang dapat diserang tetapi secara konseptual **tidak pernah** dapat dikenai efek status (seperti pintu kayu atau menara batu), solusi yang lebih bersih daripada memaksa semuanya mengimplementasikan `Combatant` penuh adalah memecah antarmuka sesuai prinsip *Interface Segregation Principle* (ISP), seperti diilustrasikan pada kotak alternatif di **Gambar 1.3**:
- `Damageable` hanya memuat kontrak pengurangan HP (`takeDamage`, `getCurrentHp`, `isAlive`).
- `StatusReceiver` memuat kontrak efek status (`applyStatus`, `resistanceTo`).

Dengan pemisahan tersebut, objek mati cukup mengimplementasikan `Damageable`, sedangkan makhluk hidup mengimplementasikan `Damageable` sekaligus `StatusReceiver` (atau `Combatant extends Damageable, StatusReceiver`). *Trade-off*-nya adalah bertambahnya jumlah antarmuka dan kebutuhan pengecekan kapabilitas pada *skill* berefek status, sehingga untuk skala demo saat ini pendekatan kontrak tunggal `Combatant` + `resistanceTo(...)` jauh lebih sederhana, konsisten, dan tetap sepenuhnya mematuhi LSP.
<!-- BAGIAN-1:SELESAI -->

<!-- BAGIAN-2:MULAI -->
<!-- BAGIAN-2:SELESAI -->

<!-- BAGIAN-3:MULAI -->
<!-- BAGIAN-3:SELESAI -->

<!-- BAGIAN-4:MULAI -->
<!-- BAGIAN-4:SELESAI -->

<!-- BAGIAN-5:MULAI -->
<!-- BAGIAN-5:SELESAI -->

<!-- KESIMPULAN:MULAI -->
<!-- KESIMPULAN:SELESAI -->
