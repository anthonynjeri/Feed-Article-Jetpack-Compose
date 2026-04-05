package com.devid_cda.feedarticlecomposeversion.di

import android.content.Context
import android.content.SharedPreferences
import com.devid_cda.feedarticlecomposeversion.network.ApiInterface
import com.devid_cda.feedarticlecomposeversion.network.ApiRoute
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.utils.AuthInterceptor
import com.devid_cda.feedarticlecomposeversion.utils.FEED_APP
import com.devid_cda.feedarticlecomposeversion.utils.MyPrefs
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideSharedPref(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences(FEED_APP, Context.MODE_PRIVATE)
    }


    @Singleton
    @Provides
    fun provideMyPref(prefs: SharedPreferences): MyPrefs {
        return MyPrefs(prefs)
    }

    @Singleton
    @Provides
    fun provideAuthInterceptor(prefs: MyPrefs): AuthInterceptor {
        return AuthInterceptor(prefs)
    }


    @Singleton
    @Provides
    fun provideOkHttp(authInterceptor: AuthInterceptor): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun provideMoshi(): Moshi {
        return Moshi.Builder().apply {
            add(KotlinJsonAdapterFactory())
        }.build()
    }


    @Singleton
    @Provides
    fun provideRetroFit(client: OkHttpClient, moshi: Moshi): Retrofit {

        return Retrofit.Builder()
            .baseUrl(ApiRoute.BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(client)
            .build()
    }

    @Singleton
    @Provides
    fun provideApiInterface(retrofit: Retrofit): ApiInterface {
        return retrofit.create(
            ApiInterface::
            class.java
        )

    }

    @Singleton
    @Provides
    fun provideRepository(api: ApiInterface, myPrefs: MyPrefs): ArticlesRepository {
        return ArticlesRepository(api, myPrefs)
    }

}