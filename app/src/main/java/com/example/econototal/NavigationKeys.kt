package com.example.econototal

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Dashboard : NavKey
@Serializable data object Assistant : NavKey
@Serializable data object Portfolio : NavKey
@Serializable data object History : NavKey
@Serializable data object Settings : NavKey
