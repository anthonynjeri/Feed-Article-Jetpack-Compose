package com.devid_cda.feedarticlecomposeversion.utils

sealed class DataResource<T> {
    data class Success<T>(val data: T) : DataResource<T>()
    data class OnError<T>(val errorMessage: Int) : DataResource<T>()
}

sealed class ActionResource {
    data class StatusCreateDeleteUpdate(val message: Int) : ActionResource()
    data class OnError(val errorMessage: Int) : ActionResource()
}