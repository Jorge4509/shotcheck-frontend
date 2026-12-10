package com.shotcheck.app.di

import com.shotcheck.app.core.network.api.AuthApiService
import com.shotcheck.app.core.network.api.EquipmentApiService
import com.shotcheck.app.core.network.api.EventApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {
    @Provides @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService = retrofit.create(AuthApiService::class.java)

    @Provides @Singleton
    fun provideEventApiService(retrofit: Retrofit): EventApiService = retrofit.create(EventApiService::class.java)

    @Provides @Singleton
    fun provideEquipmentApiService(retrofit: Retrofit): EquipmentApiService = retrofit.create(EquipmentApiService::class.java)
}
