<?php
$host = "localhost";
$user = "root";
$pass = "12345";
$dbname = "number_baseball";
mysqli_report(MYSQLI_REPORT_OFF);   //PHP 8.1 이상에서도 아래 오류 처리 코드가 실행되도록 설정
$conn = new mysqli($host, $user, $pass, $dbname);
if ($conn->connect_error) {
    http_response_code(500);
    die("DB 연결 실패");
}
$conn->set_charset("utf8mb4");
//안드로이드 앱에서 전송된 POST 데이터 받기
$player = $_POST['player'] ?? '';
$attempts = $_POST['attempts'] ?? '';
//두 값이 모두 존재하는 경우만 DB에 저장
if($player !== '' && ctype_digit($attempts) && (int)$attempts > 0){
    //입력값이 SQL 문으로 해석되지 않도록 준비된 문장 사용
    $count = (int)$attempts;
    $stmt = $conn->prepare("INSERT INTO scores (player_name, attempts) VALUES (?, ?)");
    if ($stmt && $stmt->bind_param("si", $player, $count) && $stmt->execute()) {
        echo "점수 저장 성공!";
    } else {
        http_response_code(500);
        echo "점수 저장 오류";
    }
} else {
    http_response_code(400);
    echo "데이터 부족";
}
$conn->close();
?>

