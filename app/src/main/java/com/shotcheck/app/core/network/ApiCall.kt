package com.shotcheck.app.core.network

import com.shotcheck.app.core.network.model.ErrorResponseDto
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

suspend fun <T> executeApiCall(
    json: Json,
    request: suspend () -> Response<T>,
): Result<T> = try {
    val response = request()
    if (response.isSuccessful) {
        val body = response.body()
        if (body != null) Result.success(body)
        else Result.failure(ApiException(response.code(), CODE_EMPTY_RESPONSE, MESSAGE_UNEXPECTED))
    } else {
        Result.failure(response.toApiException(json))
    }
} catch (c: CancellationException) {
    throw c
} catch (_: IOException) {
    Result.failure(ApiException(0, CODE_NETWORK_ERROR, MESSAGE_NETWORK))
} catch (_: Exception) {
    Result.failure(ApiException(0, CODE_UNEXPECTED_ERROR, MESSAGE_UNEXPECTED))
}

suspend fun executeUnitApiCall(
    json: Json,
    request: suspend () -> Response<Unit>,
): Result<Unit> = try {
    val response = request()
    if (response.isSuccessful) Result.success(Unit)
    else Result.failure(response.toApiException(json))
} catch (c: CancellationException) {
    throw c
} catch (_: IOException) {
    Result.failure(ApiException(0, CODE_NETWORK_ERROR, MESSAGE_NETWORK))
} catch (_: Exception) {
    Result.failure(ApiException(0, CODE_UNEXPECTED_ERROR, MESSAGE_UNEXPECTED))
}

private fun <T> Response<T>.toApiException(json: Json): ApiException {
    val raw = errorBody()?.string()
    val error = if (raw.isNullOrBlank()) null else runCatching {
        json.decodeFromString(ErrorResponseDto.serializer(), raw)
    }.getOrNull()
    return ApiException(
        statusCode = code(),
        code = error?.code ?: "HTTP_${code()}",
        message = error.userMessage(code()),
        fieldErrors = error?.details.orEmpty().associate { it.field to it.message },
    )
}

private fun ErrorResponseDto?.userMessage(httpStatus: Int): String {
    if (this?.code == CODE_VALIDATION_ERROR) {
        return when {
            details.any { it.field.equals("email", true) } -> "Correo incorrecto o sin datos"
            details.any { it.field.equals("password", true) } -> "Contraseña incorrecta o sin datos"
            details.any { it.field.equals("code", true) } -> "Código incorrecto o expirado"
            else -> this?.message?.takeIf { it.isNotBlank() } ?: MESSAGE_VALIDATION
        }
    }
    val backendMessage = this?.message?.takeIf { it.isNotBlank() }
    return when (httpStatus) {
        400 -> backendMessage ?: MESSAGE_VALIDATION
        401 -> MESSAGE_UNAUTHORIZED
        403 -> "No tienes permisos para realizar esta acción"
        404 -> "No se encontró la información solicitada"
        409 -> backendMessage ?: "Ya existe un registro con esos datos"
        in 500..599 -> MESSAGE_UNEXPECTED
        else -> backendMessage ?: MESSAGE_UNEXPECTED
    }
}

private const val CODE_VALIDATION_ERROR = "VALIDATION_ERROR"
private const val CODE_NETWORK_ERROR = "NETWORK_ERROR"
private const val CODE_UNEXPECTED_ERROR = "UNEXPECTED_ERROR"
private const val CODE_EMPTY_RESPONSE = "EMPTY_RESPONSE"
private const val MESSAGE_NETWORK = "No se pudo conectar con el servidor. Revisa tu conexión."
private const val MESSAGE_UNEXPECTED = "Ocurrió un error inesperado. Inténtalo de nuevo."
private const val MESSAGE_VALIDATION = "Revisa los datos ingresados"
private const val MESSAGE_UNAUTHORIZED = "Correo o contraseña incorrectos"
