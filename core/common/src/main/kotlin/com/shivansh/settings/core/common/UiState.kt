package com.shivansh.settings.core.common

data class BuildFlavorInfo(
    val isPrivilegedVariant: Boolean,
    val versionName: String,
    val versionCode: Int,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
