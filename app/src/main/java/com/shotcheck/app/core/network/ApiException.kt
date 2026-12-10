package com.shotcheck.app.core.network

class ApiException(
    val statusCode: Int,
    val code: String,
    override val message: String,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception(message)
