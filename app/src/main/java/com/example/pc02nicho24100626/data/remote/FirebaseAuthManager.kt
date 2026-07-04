package com.example.pc02nicho24100626.data.remote;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import kotlinx.coroutines.tasks.await;

object FirebaseAuthManager {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Función auxiliar para obtener el UID del usuario logueado en la app
    fun getCurrentUserUid(): String? {
        return auth.currentUser?.uid
    }

    suspend fun registerUser(name: String, email: String, password: String): Result<Unit>{
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("User ID is null")

            val user = hashMapOf(
                "name" to name,
                "email" to email
            )
            firestore.collection("users").document(uid).set(user).await()
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<Unit>{
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    fun logout(){
        auth.signOut()
    }

    /**
     * Guarda el historial de una conversión en la colección "conversiones"
     */
    suspend fun saveConversion(
        monto: Double,
        monedaOrigen: String,
        monedaDestino: String,
        resultado: Double
    ): Result<Unit> {
        return try {
            val uid = getCurrentUserUid() ?: throw Exception("Usuario no autenticado")

            val conversorData = hashMapOf(
                "uid" to uid,
                "fechaHora" to FieldValue.serverTimestamp(), // Usa la hora exacta del servidor de Firebase
                "monto" to monto,
                "monedaOrigen" to monedaOrigen,
                "monedaDestino" to monedaDestino,
                "resultado" to resultado
            )

            // .add() genera automáticamente un ID único para cada documento de conversión
            firestore.collection("conversiones").add(conversorData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}