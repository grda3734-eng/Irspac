package com.reza.irspace.data.session
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
private val Context.ds by preferencesDataStore("irspace_session")
class SessionStore(private val context:Context){
 private val tokenKey=stringPreferencesKey("token")
 suspend fun token():String?=context.ds.data.first()[tokenKey]
 suspend fun save(token:String){context.ds.edit{it[tokenKey]=token}}
 suspend fun clear(){context.ds.edit{it.remove(tokenKey)}}
 suspend fun hasSession()=!token().isNullOrBlank()
}