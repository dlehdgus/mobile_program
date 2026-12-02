package com.example.mp1404

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient() //OkHttp 클라이언트 객체 생성
    private val baseUrl = "http://10.0.2.2:8080/game/"   //Spring Boot 서버(10.0.2.2: 에뮬레이터에서 본 PC)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val etNumber = findViewById<EditText>(R.id.etNumber)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnGuess = findViewById<Button>(R.id.btnGuess)
        val btnHighScore = findViewById<Button>(R.id.btnHighScore)
        //게임 시작 요청
        btnStart.setOnClickListener {
            //서버의 /game/start 엔드포인트 호출(GET 방식)
            val request = Request.Builder()
                .url(baseUrl + "start")
                .get()
                .build()
            //서버에 비동기 요청
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        tvStatus.text = "서버 연결 실패!"
                    }
                }
                override fun onResponse(call: Call, response: Response) {
                    val msg = response.use {
                        if (it.isSuccessful) it.body?.string() else "서버 오류가 발생했습니다."
                    }
                    runOnUiThread {
                        tvStatus.text = msg
                        etNumber.text.clear()
                    }
                }
            })
        }
        //사용자가 입력한 숫자를 서버에 전송
        btnGuess.setOnClickListener {
            val numberText = etNumber.text.toString()
            //입력값 검증
            if (numberText.isEmpty()) {
                Toast.makeText(this, "숫자를 입력하세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val number = numberText.toIntOrNull()
            if (number == null || number !in 1..100) {
                Toast.makeText(this, "1~100 사이의 숫자를 입력하세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            //서버의 /game/guess 엔드포인트 호출(쿼리 파라미터로 숫자 전달)
            val request = Request.Builder()
                .url(baseUrl + "guess?number=$number")
                .get()
                .build()
            //서버에 비동기 요청
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        tvStatus.text = "서버 연결 실패!"
                    }
                }
                override fun onResponse(call: Call, response: Response) {
                    val json = response.use { it.body?.string().orEmpty() }
                    try {
                        val obj = JSONObject(json)
                        //JSON 데이터 추출
                        val msg = obj.getString("message")
                        val attempts = obj.getInt("attempts")
                        val correct = obj.getBoolean("correct")
                        //UI 업데이트(메인 스레드)
                        runOnUiThread {
                            tvStatus.text = "결과: $msg (${attempts}회 시도)"
                            if (correct) {
                                Toast.makeText(this@MainActivity, "정답입니다!",
                                    Toast.LENGTH_LONG).show()
                                sendScore(attempts)
                            }
                        }
                    } catch (e: JSONException) {
                        runOnUiThread {
                            tvStatus.text = "서버 응답을 해석할 수 없습니다."
                        }
                    }
                }
            })
        }
        //최고 점수 조회 요청
        btnHighScore.setOnClickListener {
            val request = Request.Builder()
                .url(baseUrl + "highscore")
                .get()
                .build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        tvStatus.text = "서버 연결 실패!"
                    }
                }
                override fun onResponse(call: Call, response: Response) {
                    val best = response.use {
                        if (it.isSuccessful) it.body?.string()?.trim()?.toIntOrNull() else null
                    }
                    runOnUiThread {
                        tvStatus.text = when (best) {
                            null -> "서버 오류가 발생했습니다."
                            0 -> "저장된 점수가 없습니다."
                            else -> "최고 점수: ${best}회"
                        }
                    }
                }
            })
        }
    }
    //정답을 맞힌 시도 횟수를 서버에 전송(POST)
    private fun sendScore(attempts: Int) {
        val formBody = FormBody.Builder()
            .add("attempts", attempts.toString())
            .build()
        val request = Request.Builder()
            .url(baseUrl + "score")
            .post(formBody)
            .build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                showScoreError()
            }
            override fun onResponse(call: Call, response: Response) {
                response.use { if (!it.isSuccessful) showScoreError() }
            }
        })
    }
    private fun showScoreError() {
        runOnUiThread {
            Toast.makeText(this, "점수 저장에 실패했습니다.", Toast.LENGTH_SHORT).show()
        }
    }
}