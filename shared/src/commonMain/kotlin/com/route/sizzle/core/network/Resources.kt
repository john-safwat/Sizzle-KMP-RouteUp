package com.route.sizzle.core.network

enum class Status {
    INIT, LOADING, SUCCESS, FAIL
}

sealed class Resources<T>(val status: Status, val data: T?, val error: Throwable?) {
    class Init<T>: Resources<T>(Status.INIT , null , null)
    class Loading<T>: Resources<T>(Status.LOADING , null , null)
    class Success<T>(data:T?): Resources<T>(Status.SUCCESS , data , null)
    class Fail<T>(error: Throwable?): Resources<T>(Status.FAIL , null , error)
}