package com.example.rickmorty

import android.app.Application
import androidx.room.Room
import com.example.rickmorty.characters.CharactersProvider
import com.example.rickmorty.services.CharactersDatabase
import com.example.rickmorty.characters.CharecterApi
import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RickMortyApp: Application() {
    override fun onCreate() {
        super.onCreate()

        val module = module {
            single<Navigator>{Navigator()}

            single<Retrofit> {
                Retrofit.Builder()
                    .baseUrl("https://rickandmortyapi.com/api/")
                    .addConverterFactory(GsonConverterFactory.create(
                        GsonBuilder().setStrictness(Strictness.LENIENT).create())
                    )
                    .addCallAdapterFactory(CoroutineCallAdapterFactory())
                    .build()
            }
            single<CharactersDatabase> { Room.databaseBuilder(
                this@RickMortyApp,
                CharactersDatabase::class.java,
                "my_database.db"
            ).build()}

            single<CharactersProvider> { CharactersProvider(get<Retrofit>().create(CharecterApi::class.java))}
        }
        startKoin {
            androidLogger()
            androidContext(this@RickMortyApp)
            modules(module)
        }
    }
}



