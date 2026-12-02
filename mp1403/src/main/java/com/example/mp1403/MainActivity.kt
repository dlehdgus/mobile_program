package com.example.mp1403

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

    private lateinit var answer: List<Int>
    private var attempts = 0
    private val client = OkHttpClient()
    private val baseUrl = "http://10.0.2.2:8000/number_baseball/"  //서버 주소(10.0.2.2: 에뮬레이터에서 본 PC)
    // 실제 기기에서는 10.0.2.2 대신 PC의 IP 주소를 사용
    // wsl : APM(Apache2+PHP+MariaDB)
    // netsh interface portproxy add v4tov4 listenport=8000 listenaddress=0.0.0.0 connectport=8000 connectaddress={wsl ipaddr}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val etPlayerName = findViewById<EditText>(R.id.etPlayerName)
        val etInput = findViewById<EditText>(R.id.etInput)
        val btnCheck = findViewById<Button>(R.id.btnCheck)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val btnGetHigh = findViewById<Button>(R.id.btnGetHighScore)
        answer = generateAnswer()  // 랜덤 정답 생성
        // "확인" 버튼 클릭 시
        btnCheck.setOnClickListener {
            val playerName = etPlayerName.text.toString().trim()
            if(playerName.isEmpty()) {
                Toast.makeText(this,"이름을 입력하세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val input = etInput.text.toString()
            if(input.length != 3 || !input.all { it in '0'..'9' }) {
                Toast.makeText(this,"3자리 숫자를 입력하세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if(input.toSet().size != 3) {
                Toast.makeText(this,"서로 다른 숫자를 입력하세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val guess = input.map { it.toString().toInt() }
            attempts++
            val result = checkGuess(guess)
            tvResult.text = result
            //정답이면 점수를 서버에 전송
            if(result.contains("3 스트라이크")) {
                Toast.makeText(this, "정답입니다! 점수 전송 중...", Toast.LENGTH_SHORT).show()
                sendScoreToServer(playerName, attempts)
                answer = generateAnswer()
                attempts = 0
                etInput.text.clear()
            }
        }
        //최고 점수 확인 버튼 클릭 시
        btnGetHigh.setOnClickListener {
            getHighScoreFromServer(tvResult)
        }
    }
    //무작위 3자리 숫자 생성
    private fun generateAnswer(): List<Int> {
        return (0..9).shuffled().take(3)
    }
    //입력값과 정답 비교
    private fun checkGuess(guess: List<Int>): String {
        var strike = 0
        var ball = 0
        for(i in 0..2){
            if(guess[i] == answer[i]) strike++
            else if(guess[i] in answer) ball++
        }
        return when {
            strike == 3 -> "3 스트라이크!"
            strike == 0 && ball == 0 -> "아웃!"
            else -> "${strike} 스트라이크, ${ball} 볼"
        }
    }
    //점수를 서버에 전송(POST)
    private fun sendScoreToServer(player: String, attempts: Int) {
        val formBody = FormBody.Builder()
            .add("player", player)
            .add("attempts", attempts.toString())
            .build()
        val request = Request.Builder()
            .url(baseUrl + "save_score.php")
            .post(formBody)
            .build()
        client.newCall(request).enqueue(object: Callback{
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity,"점수 전송 실패",Toast.LENGTH_SHORT).show()
                }
            }
            override fun onResponse(call: Call, response: Response) {
                val message = response.use {
                    if (it.isSuccessful) "점수 전송 완료!" else "점수 전송 실패"
                }
                runOnUiThread {
                    Toast.makeText(this@MainActivity,message,Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
    //최고 점수를 서버에서 가져오기(GET)
    private fun getHighScoreFromServer(tvResult: TextView) {
        val request = Request.Builder()
            .url(baseUrl + "get_high_score.php")
            .get()
            .build()
        client.newCall(request).enqueue(object: Callback{
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity,"서버 연결 실패",Toast.LENGTH_SHORT).show()
                }
            }
            override fun onResponse(call: Call, response: Response) {
                val message = response.use {
                    if (!it.isSuccessful) {
                        "서버 오류가 발생했습니다."
                    } else {
                        try {
                            //저장된 점수가 없으면 서버는 null을 응답
                            val json = it.body?.string().orEmpty().trim()
                            if (json == "null") {
                                "저장된 점수가 없습니다."
                            } else {
                                val obj = JSONObject(json)
                                val player = obj.getString("player_name")
                                val attempts = obj.getInt("attempts")
                                "최고 점수: $player - ${attempts}회"
                            }
                        } catch (e: JSONException) {
                            "서버 응답을 해석할 수 없습니다."
                        }
                    }
                }
                runOnUiThread {
                    tvResult.text = message
                }
            }
        })
    }
}