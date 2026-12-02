package com.example.demo;
public class GameResult {
    private String message;       //게임 결과 메시지(예: "UP", "DOWN", "정답입니다!")
    private int attempts;         //현재까지의 시도 횟수를 저장할 변수
    private boolean correct;      //정답 여부를 저장할 변수(true는 정답, false는 오답)
    public GameResult(String message, int attempts, boolean correct) {
        this.message = message;
        this.attempts = attempts;
        this.correct = correct;
    }
    public String getMessage() { return message; }
    public int getAttempts() { return attempts; }
    public boolean isCorrect() { return correct; }
}        
