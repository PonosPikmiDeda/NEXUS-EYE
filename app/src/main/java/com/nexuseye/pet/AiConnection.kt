package com.nexuseye.pet

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object AiConnection {
    data class Provider(val name:String,val endpoint:String,val model:String,val description:String)
    data class Config(val name:String,val endpoint:String,val model:String,val key:String,val paidApproved:Boolean=false)
    private const val PREFS="nexus_ai"
    private const val CONFIG="encrypted_config"
    private const val RANKINGS_KEY="encrypted_rankings_key"
    private const val KEY_ALIAS="nexus_eye_ai_key_v1"

    fun save(context:Context, config:Config) {
        val json=JSONObject().put("name",config.name).put("endpoint",config.endpoint)
            .put("model",config.model).put("key",config.key).put("paidApproved",config.paidApproved).toString()
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,secretKey())
        val encrypted=cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        val packed=Base64.encodeToString(cipher.iv,Base64.NO_WRAP)+"."+Base64.encodeToString(encrypted,Base64.NO_WRAP)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(CONFIG,packed).apply()
    }
    fun read(context:Context):Config? {
        return try {
            val packed=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(CONFIG,null)
                ?: return null
            val parts=packed.split(".")
            if(parts.size != 2) return null
            val cipher=Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE,secretKey(),GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)))
            val json=JSONObject(String(cipher.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),Charsets.UTF_8))
            Config(json.getString("name"),json.getString("endpoint"),json.getString("model"),json.getString("key"),json.optBoolean("paidApproved",false))
        } catch(_:Exception) { null }
    }

    fun saveRankingsKey(context:Context, value:String) {
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,secretKey())
        val encrypted=cipher.doFinal(value.trim().toByteArray(Charsets.UTF_8))
        val packed=Base64.encodeToString(cipher.iv,Base64.NO_WRAP)+"."+Base64.encodeToString(encrypted,Base64.NO_WRAP)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(RANKINGS_KEY,packed).apply()
    }
    fun readRankingsKey(context:Context):String {
        return try {
            val packed=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(RANKINGS_KEY,null) ?: return ""
            val parts=packed.split(".")
            if(parts.size!=2) return ""
            val cipher=Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE,secretKey(),GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)))
            String(cipher.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),Charsets.UTF_8)
        } catch(_:Exception) { "" }
    }

    private fun secretKey():SecretKey {
        val store=KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS,null) as? SecretKey)?.let{return it}
        val generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }

    fun chat(config:Config,prompt:String):String {
        if (config.name.startsWith("OpenRouter") && config.model != "openrouter/free" &&
            !config.model.endsWith(":free") && !config.paidApproved) {
            throw IllegalStateException("Платная модель не подтверждена в настройках NEXUS.")
        }
        val url=URL(config.endpoint.trimEnd('/')+"/chat/completions")
        val connection=url.openConnection() as HttpURLConnection
        connection.requestMethod="POST"
        connection.connectTimeout=20000
        connection.readTimeout=60000
        connection.doOutput=true
        connection.setRequestProperty("Content-Type","application/json")
        if(config.key.isNotBlank()) connection.setRequestProperty("Authorization","Bearer ${config.key}")
        val body=JSONObject().put("model",config.model)
            .put("messages",JSONArray().put(JSONObject().put("role","system").put("content","Ты — NEXUS, дружелюбный и полезный цифровой питомец. Отвечай на языке пользователя."))
                .put(JSONObject().put("role","user").put("content",prompt)))
            .put("temperature",0.7).toString()
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val code=connection.responseCode
        val stream=if(code in 200..299) connection.inputStream else connection.errorStream
        val response=stream.bufferedReader().use{it.readText()}
        connection.disconnect()
        if(code !in 200..299) throw IllegalStateException("HTTP $code: "+try{JSONObject(response).optJSONObject("error")?.optString("message") ?: response.take(240)}catch(_:Exception){response.take(240)})
        return JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","Пустой ответ от модели.")
    }
}
