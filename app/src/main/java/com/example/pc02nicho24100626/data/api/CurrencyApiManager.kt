package com.example.pc02nicho24100626.data.api

import com.google.firebase.firestore.FirebaseFirestore
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import com.google.firebase.firestore.FieldValue
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Date

@Serializable
data class FrankfurterResponse(
    val base: String,
    val rates: Map<String, Double>
)

object CurrencyApiManager {

    private val firestore = FirebaseFirestore.getInstance()
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun getExchangeRate(fromCurrency: String, toCurrency: String): Result<Double> {
        if (fromCurrency == toCurrency) return Result.success(1.0)

        return try {
            // 1. Intentar obtener los datos guardados en Firestore
            val docRef = firestore.collection("tasas_cambio").document(fromCurrency).get().await()

            if (docRef.exists()) {
                val ultimaActualizacion = docRef.getTimestamp("ultimaActualizacion")?.toDate()
                val ratesMap = docRef.get("rates") as? Map<String, Double>

                // Validar si los datos tienen menos de 24 horas de antigüedad
                if (ultimaActualizacion != null && ratesMap != null && !isCacheExpired(ultimaActualizacion)) {
                    val rate = ratesMap[toCurrency]
                    if (rate != null) {
                        return Result.success(rate) // Retorna la tasa guardada en Firebase
                    }
                }
            }

            // 2. Si no hay cache o ya expiró, consultamos la API externa
            val url = "https://api.frankfurter.app/latest?from=$fromCurrency"
            val response: FrankfurterResponse = client.get(url).body()

            // 3. Guardar (actualizar) los nuevos valores en Firestore para la siguiente ocasión
            val datosParaGuardar = hashMapOf(
                "ultimaActualizacion" to FieldValue.serverTimestamp(),
                "rates" to response.rates
            )
            firestore.collection("tasas_cambio").document(fromCurrency).set(datosParaGuardar).await()
            // Nota: .launch() o dejarlo correr en segundo plano para no retrasar la UI

            val rateApi = response.rates[toCurrency]
            if (rateApi != null) {
                Result.success(rateApi)
            } else {
                Result.failure(Exception("No se encontró la divisa destino en el proveedor."))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Función auxiliar para verificar si pasaron más de 24 horas (en milisegundos)
    private fun isCacheExpired(lastUpdate: Date): Boolean {
        val transcurrido = Date().time - lastUpdate.time
        val veinticuatroHoras = 24 * 60 * 60 * 1000
        return transcurrido > veinticuatroHoras
    }
}