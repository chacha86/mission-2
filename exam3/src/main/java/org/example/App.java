package org.example;

import java.util.Scanner;

public class App {
    private final Scanner sc = new Scanner(System.in);
    private final WiseSayingController controller = new WiseSayingController(sc);

    public void run() {
        System.out.println("== 명언 앱 ==");

        while (true) {
            System.out.print("명령) ");
            String cmd = sc.nextLine().trim();

            if (cmd.equals("종료")) break;
            else if (cmd.equals("등록")) controller.add();
            else if (cmd.equals("목록")) controller.list();
            else if (cmd.startsWith("삭제")) controller.remove(cmd);
            else if (cmd.startsWith("수정")) controller.update(cmd);
            else if (cmd.equals("빌드")) controller.build();
            else if (cmd.isBlank()) continue;
            else System.out.println("알 수 없는 명령입니다.");
        }
    }
}