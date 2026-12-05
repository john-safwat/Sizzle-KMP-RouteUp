package com.route.sizzle.core.routes

import kotlinx.serialization.Serializable


@Serializable
data object HomeRoute
@Serializable
data class DetailsRoute(val id: String)
