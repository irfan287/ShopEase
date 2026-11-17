package com.shopease.app.data.repository

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

// One place that turns any AI failure into a message the user understands.
// Order matters: SocketTimeoutException and SSLException are both IOExceptions,
// so they must be checked before the general IOException.
fun Throwable.toAiErrorMessage(): String = when {
    this is SocketTimeoutException ->
        "The AI is taking too long to respond. Please try again."
    this is SSLException ->
        "A secure connection to the AI service couldn't be made on this network."
    this is IOException ->
        "No internet connection. Please check your network and try again."
    this is HttpException && (code() == 429 || code() == 503) ->
        "The AI is very busy right now. Please try again in a minute."
    this is EmptyAiReplyException ->
        "Sorry, I couldn't get an answer for that. Please try asking in a different way."
    else ->
        "The AI is unavailable right now. Please try again later."
}