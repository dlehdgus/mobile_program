package com.example.demo;
import org.springframework.stereotype.Service;
import java.util.Random;
@Service
public class GameService {
    private int answer = 0;       //정답 숫자를 저장할 변수
    private int attempts = 0;     //시도 횟수를 저장할 변수
    //게임을 시작하거나 다시 시작할 때 호출되는 메서드
    public void generateAnswer() {
        answer = new Random().nextInt(100) + 1;
        attempts = 0;
    }
    //사용자가 입력한 숫자를 검사
    public GameResult checkGuess(int number) {
        if (answer == 0) {            //게임 시작 전에 추측하면 자동으로 시작
            generateAnswer();
        }
        if (number < 1 || number > 100) {
            return new GameResult("1~100 사이의 숫자를 입력하세요.", attempts, false);
        }
        attempts++;
        if (number == answer) {
            return new GameResult("정답입니다!", attempts, true);
        } else if (number < answer) {
            return new GameResult("Up!", attempts, false);
        } else {
            return new GameResult("Down!", attempts, false);
        }
    }
}
