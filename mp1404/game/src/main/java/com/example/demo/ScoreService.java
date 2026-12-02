package com.example.demo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
@Service
public class ScoreService {
    private final Path file;      //서버를 다시 시작해도 점수가 유지되도록 파일에 저장
    public ScoreService(@Value("${game.score-file}") String file) {
        this.file = Path.of(file);
    }
    //정답을 맞힌 시도 횟수를 한 줄씩 저장
    public synchronized void save(int attempts) throws IOException {
        Files.writeString(file, attempts + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    //최고 점수(최소 시도 횟수) 조회, 저장된 점수가 없으면 0
    public synchronized int findBest() throws IOException {
        if (!Files.exists(file)) {
            return 0;
        }
        return Files.readAllLines(file).stream()
                .filter(line -> !line.isBlank())
                .mapToInt(line -> Integer.parseInt(line.trim()))
                .min().orElse(0);
    }
}
