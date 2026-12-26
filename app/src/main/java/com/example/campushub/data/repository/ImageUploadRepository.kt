package com.example.campushub.data.repository

import android.content.Context
import android.net.Uri
import com.example.campushub.Secrets.API_KEY
import com.google.firebase.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton



@Singleton
class ImageUploadRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
){
    suspend fun uploadImage(uri: Uri) : String = withContext(Dispatchers.IO){
        val inputStream = context.contentResolver.openInputStream(uri)?:throw Exception("Could not open image")
        val imageBytes = inputStream.readBytes()
        inputStream.close()
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("image","upload.jpg",imageBytes.toRequestBody("image/jpg".toMediaTypeOrNull())).build()
        val request = Request.Builder().url("https://api.imgbb.com/1/upload?key=${API_KEY}").post(requestBody).build()
        val response = okHttpClient.newCall(request).execute()
        val responseBody = response.body?.string()?:throw Exception("Empy response from ImgBB")
        if(!response.isSuccessful){
            throw Exception("Upload failed (${response.code}):$responseBody")
        }
        JSONObject(responseBody).getJSONObject("data").getString("url")
    }
}


