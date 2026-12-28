package pl.uczelnia.safedocs_wersja2

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface VatApi {
    suspend fun pobierzPodmiotPoNip(nip: String, data: String): PodmiotVat?
    suspend fun sprawdzRachunek(nip: String, nrb: String, data: String): Boolean
}

class VatApiKtor(
    private val klient: HttpClient = tworzKlienta()
) : VatApi {

    override suspend fun pobierzPodmiotPoNip(nip: String, data: String): PodmiotVat? =
        klient.get("$ADRES/search/nip/$nip") {
            parameter("date", data)
        }.body<WykazVatResponseDto>().naModel()

    override suspend fun sprawdzRachunek(nip: String, nrb: String, data: String): Boolean {
        val odpowiedz: String = klient.get("$ADRES/check/nip/$nip/bank-account/$nrb") {
            parameter("date", data)
        }.body()
        return odpowiedz.contains("\"accountAssigned\":\"TAK\"")
    }

    private companion object {
        const val ADRES = "https://wykazpodatnikowvat.mf.gov.pl/api"
    }
}