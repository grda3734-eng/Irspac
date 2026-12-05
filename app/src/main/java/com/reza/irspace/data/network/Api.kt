package com.reza.irspace.data.network
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import java.util.concurrent.TimeUnit
import com.reza.irspace.data.session.SessionStore
import kotlinx.coroutines.runBlocking
object ApiFactory {
 const val BASE_URL="https://ir-space.rezayoopa.workers.dev/"
 fun create(session:SessionStore): ApiService {
  val auth=Interceptor { chain -> val token=runBlocking { session.token() }; val req=chain.request().newBuilder().apply { if(!token.isNullOrBlank()) addHeader("Authorization","Bearer $token") }.build(); chain.proceed(req) }
  val client=OkHttpClient.Builder().addInterceptor(auth).connectTimeout(20,TimeUnit.SECONDS).readTimeout(60,TimeUnit.SECONDS).writeTimeout(30,TimeUnit.SECONDS).build()
  return Retrofit.Builder().baseUrl(BASE_URL).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(ApiService::class.java)
 }
}