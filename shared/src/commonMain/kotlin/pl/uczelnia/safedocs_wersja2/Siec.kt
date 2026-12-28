package pl.uczelnia.safedocs_wersja2

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.defaultRequest

const val BASE_URL_VAT = "https://wykazpodatnikowvat.mf.gov.pl/api/"

data class PodmiotVat(
    val nazwa: String,
    val nip: String,
    val statusVat: String,
    val regon: String,
    val krs: String?,
    val adres: String,
    val rachunkiBankowe: List<String>,
    val requestId: String
)
@Serializable
data class WykazVatResponseDto(
    val result: WykazVatResultDto? = null
)

@Serializable
data class WykazVatResultDto(
    val subject: PodmiotVatDto? = null,
    val requestId: String? = null
)

@Serializable
data class PodmiotVatDto(
    val name: String? = null,
    val nip: String? = null,
    val statusVat: String? = null,
    val regon: String? = null,
    val krs: String? = null,
    val residenceAddress: String? = null,
    val workingAddress: String? = null,
    val accountNumbers: List<String> = emptyList()
)

fun WykazVatResponseDto.naModel(): PodmiotVat? {
    val subject = result?.subject ?: return null

    return PodmiotVat(
        nazwa = subject.name?.trim().orEmpty().ifBlank { "Brak nazwy" },
        nip = subject.nip.orEmpty(),
        statusVat = subject.statusVat?.replaceFirstChar { it.uppercase() } ?: "Nieznany",
        regon = subject.regon ?: "Brak",
        krs = subject.krs?.takeIf { it.isNotBlank() },
        adres = subject.residenceAddress
            ?: subject.workingAddress
            ?: "Brak adresu",
        rachunkiBankowe = subject.accountNumbers,
        requestId = result.requestId ?: "brak"
    )
}
internal fun HttpClientConfig<*>.konfiguracjaKlienta() {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000L
        requestTimeoutMillis = 15_000L
    }
    defaultRequest {
        url(BASE_URL_VAT)
    }
}
fun tworzKlienta(): HttpClient =
    HttpClient { konfiguracjaKlienta() }
internal fun tworzKlienta(silnik: HttpClientEngine): HttpClient =
    HttpClient(silnik) { konfiguracjaKlienta() }
