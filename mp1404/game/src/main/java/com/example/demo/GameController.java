package com.example.demo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
@RestController
@RequestMapping("/game")
@CrossOrigin(origins = "*")        //안드로이드나 웹 클라이언트 접근 허용
public class GameController {
    private final GameService gameService;
    private final ScoreService scoreService;
    public GameController(GameService gameService, ScoreService scoreService) {
        this.gameService = gameService;
        this.scoreService = scoreService;
    }
    //GET 요청으로 /game/start 형태로 접근 시 호출
    @GetMapping("/start")
    public String startGame() {
        gameService.generateAnswer();
        return "게임이 시작되었습니다! \n 1~100 사이의 숫자를 맞혀보세요.";
    }
    //GET 요청으로 /game/guess?number=숫자 형태로 접근 시 호출
    @GetMapping("/guess")
    public GameResult guess(@RequestParam("number") int number) {
        return gameService.checkGuess(number);
    }
    //POST 요청으로 /game/score에 시도 횟수를 전송하면 점수 저장
    @PostMapping("/score")
    public ResponseEntity<String> saveScore(@RequestParam("attempts") int attempts) throws IOException {
        if (attempts < 1) {
            return ResponseEntity.badRequest().body("시도 횟수가 올바르지 않습니다.");
        }
        scoreService.save(attempts);
        return ResponseEntity.ok("점수가 저장되었습니다.");
    }
    //GET 요청으로 /game/highscore에 접근 시 최고 점수(최소 시도 횟수) 반환, 없으면 0
    @GetMapping("/highscore")
    public int highScore() throws IOException {
        return scoreService.findBest();
    }
}
