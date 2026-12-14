package cl.duocuc.cimuc.data.remote

import cl.duocuc.cimuc.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiFactory {
    fun cimApi(baseUrl: String = BuildConfig.CIM_API_BASE_URL): CimApi =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CimApi::class.java)

    fun crossrefApi(): CrossrefApi =
        Retrofit.Builder()
            .baseUrl("https://api.crossref.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CrossrefApi::class.java)
}
