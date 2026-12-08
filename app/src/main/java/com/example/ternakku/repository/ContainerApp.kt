package com.example.ternakku.repository

import android.content.Context

interface ContainerApp {
    val repository: RepositoryTernak
}

class DefaultContainerApp(
    private val context: Context
) : ContainerApp {

    override val repository: RepositoryTernak by lazy {
        RepositoryTernak(
            sessionManager = SessionManager(context)
        )
    }
}
