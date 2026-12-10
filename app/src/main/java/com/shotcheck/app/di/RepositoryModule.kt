package com.shotcheck.app.di

import com.shotcheck.app.domain.repository.EventoRepository
import com.shotcheck.app.domain.repository.ProductoRepository
import com.shotcheck.app.domain.repository.SesionRepository
import com.shotcheck.app.features.auth.data.repository.SesionRepositoryImpl
import com.shotcheck.app.features.events.data.repository.EventoRepositoryImpl
import com.shotcheck.app.features.products.data.repository.ProductoRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindSesionRepository(impl: SesionRepositoryImpl): SesionRepository

    @Binds @Singleton
    abstract fun bindEventoRepository(impl: EventoRepositoryImpl): EventoRepository

    @Binds @Singleton
    abstract fun bindProductoRepository(impl: ProductoRepositoryImpl): ProductoRepository
}
