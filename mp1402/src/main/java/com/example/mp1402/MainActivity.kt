package com.example.mp1402

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private val apiKey = BuildConfig.OPENWEATHER_API_KEY    //local.properties에 설정한 값
    lateinit var textViewWeather: TextView
    lateinit var buttonFetch : Button
    lateinit var editTextCity : EditText
    lateinit var imageViewWeatherIcon : ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        buttonFetch = findViewById(R.id.buttonFetch)
        textViewWeather= findViewById(R.id.textViewWeather)
        editTextCity= findViewById(R.id.editTextCity)
        imageViewWeatherIcon = findViewById(R.id.imageViewWeatherIcon)
        //버튼 클릭 시 날씨 정보를 요청
        buttonFetch.setOnClickListener {
            val city = editTextCity.text.toString().trim()
            if (city.isNotEmpty()) {
                fetchWeather(city)
            } else {
                textViewWeather.text = "도시 이름을 입력하세요."
            }
        }
    }
    //날씨 정보를 API에서 가져오기
    private fun fetchWeather(city: String) {
        //OpenWeatherMap API의 URL 구성
        if (apiKey.isEmpty()) {
            textViewWeather.text = "API Key가 설정되지 않았습니다."
            return
        }
        val url = "https://api.openweathermap.org/data/2.5/weather".toHttpUrl().newBuilder()
            .addQueryParameter("q", city)
            .addQueryParameter("appid", apiKey)
            .addQueryParameter("units", "metric")
            .build()
        val request = Request.Builder().url(url).build()        //HTTP 요청 객체 생성
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                showError("날씨 정보를 가져오는 데 실패했습니다.")
            }
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        val message = when (it.code) {
                            401 -> "API Key가 올바르지 않습니다."
                            404 -> "도시 정보를 찾을 수 없습니다."
                            else -> "날씨 정보를 가져오는 데 실패했습니다."
                        }
                        showError(message)
                        return
                    }
                    //응답 데이터가 성공적이면 JSON 파싱
                    try {
                        val json = JSONObject(it.body?.string().orEmpty())
                        val temp = json.getJSONObject("main").getDouble("temp")
                        val weather = json.getJSONArray("weather").getJSONObject(0)
                        val description = weather.getString("description")
                        val iconCode = weather.getString("icon")
                        val iconUrl = "https://openweathermap.org/img/wn/${iconCode}@2x.png"
                        val currentTime = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            Locale.getDefault()
                        ).format(Date())
                        runOnUiThread {
                            if (isDestroyed) return@runOnUiThread
                            textViewWeather.text =
                                "$city 현재 온도: $temp°C\n날씨: $description\n조회 시각: $currentTime"
                            Glide.with(this@MainActivity)
                                .load(iconUrl)
                                .into(imageViewWeatherIcon)
                        }
                    } catch (e: JSONException) {
                        showError("날씨 정보를 가져오는 데 실패했습니다.")
                    }
                }
            }
        })
    }
    //오류 메시지를 출력하고 이전 날씨 아이콘 제거
    private fun showError(message: String) {
        runOnUiThread {
            if (isDestroyed) return@runOnUiThread
            textViewWeather.text = message
            Glide.with(this).clear(imageViewWeatherIcon)
        }
    }
}
