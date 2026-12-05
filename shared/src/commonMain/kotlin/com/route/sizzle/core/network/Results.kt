package com.route.sizzle.core.network

sealed class Results<T> {
    class Success<T>(val data: T?) : Results<T>()
    class Fail<T>(val error: Throwable) : Results<T>()
}