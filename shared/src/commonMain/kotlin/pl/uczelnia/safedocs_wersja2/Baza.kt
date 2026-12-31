package pl.uczelnia.safedocs_wersja2

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.Update
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import androidx.room3.AutoMigration
import androidx.room3.ColumnInfo


@Entity(tableName = "kategorie")
data class KategoriaEntity(
    @PrimaryKey(autoGenerate = false) val id: Int,
    val nazwa: String
)
@Entity(
    tableName = "dokumenty",
    foreignKeys = [
        ForeignKey(
            entity = KategoriaEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class DokumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val fileName: String,
    val mimeType: String,
    val sizeInBytes: Long,
    val createdAt: String,
    val categoryId: Int,
    val status: String,
    val isPinned: Boolean,
    val imagePath: String? = null
)

@Entity(tableName = "podmioty_vat")
data class PodmiotVatEntity(
    @PrimaryKey val nip: String,
    val nazwa: String,
    val statusVat: String,
    val regon: String,
    val krs: String?,
    val adres: String,
    val requestId: String,
    val dataSprawdzenia: String,
    @ColumnInfo(defaultValue = "")
    val rachunkiBankowe: String = ""
)
@Dao
interface KategoriaDao {
    @Query("SELECT * FROM kategorie ORDER BY id ASC")
    fun obserwujWszystkie(): Flow<List<KategoriaEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun wstawWszystkie(kategorie: List<KategoriaEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun wstaw(kategoria: KategoriaEntity)

    @Query("DELETE FROM kategorie WHERE id = :id")
    suspend fun usun(id: Int)
}

@Dao
interface DokumentDao {
    @Query("SELECT * FROM dokumenty ORDER BY isPinned DESC, createdAt DESC")
    fun obserwujWszystkie(): Flow<List<DokumentEntity>>

    @Query("SELECT * FROM dokumenty WHERE id = :id")
    suspend fun pobierzPoId(id: Int): DokumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun wstawWszystkie(dokumenty: List<DokumentEntity>)

    @Insert
    suspend fun wstaw(dokument: DokumentEntity): Long

    @Update
    suspend fun aktualizuj(dokument: DokumentEntity)

    @Query("DELETE FROM dokumenty WHERE id = :id")
    suspend fun usun(id: Int)

    @Query("DELETE FROM dokumenty")
    suspend fun usunWszystkie()

    @Query("""
    SELECT * FROM dokumenty
    WHERE (:kategoriaId IS NULL OR categoryId = :kategoriaId)
      AND (:tylkoPrzypiete = 0 OR isPinned = 1)
      AND (title LIKE '%' || :fraza || '%' OR fileName LIKE '%' || :fraza || '%')
    ORDER BY isPinned DESC, createdAt DESC
""")
    fun wyszukaj(
        fraza: String,
        kategoriaId: Int?,
        tylkoPrzypiete: Boolean
    ): Flow<List<DokumentEntity>>

    @Query("UPDATE dokumenty SET status = :nowyStatus WHERE status = :staryStatus")
    suspend fun zmienStatusWszystkich(staryStatus: String, nowyStatus: String)

}

@Dao
interface PodmiotVatDao {
    @Query("SELECT * FROM podmioty_vat ORDER BY dataSprawdzenia DESC")
    fun obserwujWszystkie(): Flow<List<PodmiotVatEntity>>

    @Query("SELECT * FROM podmioty_vat WHERE nip = :nip")
    fun obserwujPoNip(nip: String): Flow<PodmiotVatEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun zapisz(podmiot: PodmiotVatEntity)

    @Query("DELETE FROM podmioty_vat")
    suspend fun usunWszystkie()
}
@Database(
    entities = [
        KategoriaEntity::class,
        DokumentEntity::class,
        PodmiotVatEntity::class
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
@ConstructedBy(BazaDanychConstructor::class)
abstract class BazaDanych : RoomDatabase() {
    abstract fun kategoriaDao(): KategoriaDao
    abstract fun dokumentDao(): DokumentDao
    abstract fun podmiotVatDao(): PodmiotVatDao
}

@Suppress("KotlinNoActualForExpect")
expect object BazaDanychConstructor : RoomDatabaseConstructor<BazaDanych> {
    override fun initialize(): BazaDanych
}

fun tworzBaze(builder: RoomDatabase.Builder<BazaDanych>): BazaDanych =
    builder.setDriver(BundledSQLiteDriver()).build()

fun DokumentEntity.naModel(): Dokument = Dokument(
    id = id,
    title = title,
    fileName = fileName,
    mimeType = mimeType,
    sizeInBytes = sizeInBytes,
    createdAt = LocalDateTime.parse(createdAt),
    category = categoryId,
    status = runCatching { DocumentStatus.valueOf(status) }
        .getOrDefault(DocumentStatus.ODBLOKOWANY),
    isPinned = isPinned,
    imagePath = imagePath
)

fun Dokument.naEncje(): DokumentEntity = DokumentEntity(
    id = id,
    title = title,
    fileName = fileName,
    mimeType = mimeType,
    sizeInBytes = sizeInBytes,
    createdAt = createdAt.toString(),
    categoryId = category,
    status = status.name,
    isPinned = isPinned,
    imagePath = imagePath
)

fun PodmiotVatEntity.naModel(): PodmiotVat = PodmiotVat(
    nip = nip,
    nazwa = nazwa,
    statusVat = statusVat,
    regon = regon,
    krs = krs,
    adres = adres,
    rachunkiBankowe = if (rachunkiBankowe.isBlank()) {
        emptyList()
    } else {
        rachunkiBankowe.split(",")
    },
    requestId = requestId
)

fun PodmiotVat.naEncje(dataSprawdzenia: String): PodmiotVatEntity = PodmiotVatEntity(
    nip = nip,
    nazwa = nazwa,
    statusVat = statusVat,
    regon = regon,
    krs = krs,
    adres = adres,
    requestId = requestId,
    dataSprawdzenia = dataSprawdzenia,
    rachunkiBankowe = rachunkiBankowe.joinToString(",")
)