package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class WiseSayingController {

    private final Scanner sc;
    private final WiseSayingService service;

    public WiseSayingController(Scanner sc) {
        this.sc = sc;
        this.service = new WiseSayingService(new WiseSayingRepository());
    }

    public void add() {
        System.out.print("명언 : ");
        String content = sc.nextLine();
        System.out.print("작가 : ");
        String author = sc.nextLine();

        int id = service.create(content, author);
        System.out.printf("%d번 명언이 등록되었습니다.%n", id);
    }

    public void list() {
        System.out.println("번호 / 작가 / 명언");
        System.out.println("----------------------");
        List<WiseSaying> all = service.findAllSortedDesc();
        for (WiseSaying ws : all) {
            System.out.printf("%d / %s / %s%n", ws.getId(), ws.getAuthor(), ws.getContent());
        }
    }

    public void remove(String cmd) {
        Integer id = parseId(cmd);
        if (id == null) {
            System.out.println("형식: 삭제?id=숫자");
            return;
        }
        boolean ok = service.deleteById(id);
        if (ok) System.out.printf("%d번 명언이 삭제되었습니다.%n", id);
        else System.out.printf("%d번 명언은 존재하지 않습니다.%n", id);
    }

    public void update(String cmd) {
        Integer id = parseId(cmd);
        if (id == null) {
            System.out.println("형식: 수정?id=숫자");
            return;
        }
        WiseSaying cur = service.findById(id);
        if (cur == null) {
            System.out.printf("%d번 명언은 존재하지 않습니다.%n", id);
            return;
        }

        System.out.printf("명언(기존) : %s%n", cur.getContent());
        System.out.print("명언 : ");
        String newContent = sc.nextLine();
        if (newContent.isBlank()) newContent = cur.getContent();

        System.out.printf("작가(기존) : %s%n", cur.getAuthor());
        System.out.print("작가 : ");
        String newAuthor = sc.nextLine();
        if (newAuthor.isBlank()) newAuthor = cur.getAuthor();

        service.updateById(id, newContent, newAuthor);
    }

    public void build() {
        service.buildDataJson();
        System.out.println("data.json 파일의 내용이 갱신되었습니다.");
    }

    private Integer parseId(String cmd) {
        int q = cmd.indexOf('?');
        if (q < 0) return null;
        String qs = cmd.substring(q + 1);
        String[] kv = qs.split("=", 2);
        if (kv.length != 2 || !kv[0].trim().equals("id")) return null;
        try { return Integer.parseInt(kv[1].trim()); } catch (NumberFormatException e) { return null; }
    }
}