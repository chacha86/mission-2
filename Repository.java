// WiseSayingRepository.java (새로 생성할 파일)

package org.example;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Repository {
    public static List<WiseSaying> WiseSayingList = new ArrayList<>();
    public static Integer currentLastQuoteId = 0;

    public Repository() {
        loadQuotesFromFile();
    }

    public static void loadQuotesFromFile() {
        String baseDir = "./db/wiseSaying/";
        int lastQuoteId = -1;

        Path lastIdPath = Paths.get(baseDir, "lastId.txt");
        if (Files.exists(lastIdPath)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(lastIdPath.toFile()))) {
                lastQuoteId = Integer.parseInt(reader.readLine());
            } catch (IOException | NumberFormatException e) {
                lastQuoteId = -1;
            }
        }

        for (int i = 0; i <= lastQuoteId; i++) {
            Path filePath = Paths.get(baseDir, i + ".json");

            if (!Files.exists(filePath)) {
                continue;
            }

            WiseSaying wiseSaying = Util.jsonReader(i);
            if (wiseSaying.isFlag()) {
                WiseSayingList.add(wiseSaying);
                currentLastQuoteId = lastQuoteId;
            }
        }
    }


    public static String viewQuote() {
        StringBuilder sb = new StringBuilder();
        for (WiseSaying wiseSaying : WiseSayingList) {
            if (wiseSaying.isFlag()) {
                sb.append(wiseSaying.getId()+1 + " / ")
                        .append(wiseSaying.getQuote())
                        .append(" / ")
                        .append(wiseSaying.getAuthor())
                        .append("\n");
            }
        }
        return sb.toString();
    }

    public static String deleteQuote(int level) {
        Util.showMessage("삭제하실 명언 번호를 입력해주세요.");
        int id;
        String result = "";
        try {
            id = Integer.parseInt(Util.getUserInput());
        } catch (NumberFormatException e) {
            result = "숫자만 입력할 수 있습니다.";
            return result;
        }

        int index = id - 1;

        if (index < 0 || index >= WiseSayingList.size()) {
            result = "존재하지 않는 명언 번호입니다.";
            return result;
        }

        WiseSaying wiseSayingToDelete = WiseSayingList.get(index);
        if (wiseSayingToDelete.isFlag()) {
            wiseSayingToDelete.setFlag(false);
            result = "성공적으로 삭제 되었습니다.";
            return result;
        } else {
            result = "이미 삭제된 명언입니다.";
            return result;
        }
    }

    public static String updateQuote(int level) {
        int id;
        String result = "";
        try {
            Util.showMessage("수정하실 명언 번호를 입력해주세요.");
            id = Integer.parseInt(Util.getUserInput());
        } catch (NumberFormatException e) {
            result = "숫자만 입력할 수 있습니다.";
            return result;
        }

        int index = id - 1;

        if (index < 0 || index >= WiseSayingList.size()) {
            result = "존재하지 않는 명언 번호입니다.";
            return result;
        }

        WiseSaying wiseSayingToUpdate = WiseSayingList.get(index);

        if (!wiseSayingToUpdate.isFlag()) {
            result = "삭제된 명언은 수정할 수 없습니다.";
            return result;
        }
        Util.showMessage("수정하실 명언 내용을 입력해주세요.");
        String quote = Util.getUserInput();

        if (quote == null || quote.trim().isEmpty()) {
            result = "명언 내용은 비워둘 수 없습니다.";
            return result;
        }

        wiseSayingToUpdate.setQuote(quote);
        result = "성공적으로 수정되었습니다.";
        return result;
    }

    public static String buildQuote() {
        String absolutePath = "./db/wiseSaying/data.json";
        String result = "";
        try {
            Path filePath = Paths.get(absolutePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
            FileOutputStream fileOutputStream = new FileOutputStream(absolutePath);
            String word = Util.jsonBuilderToList(WiseSayingList);
            byte b[] = word.getBytes();
            fileOutputStream.write(b);
            fileOutputStream.close();
            result ="명언 데이터가 성공적으로 빌드되었습니다.";
            return result;
        } catch (Exception e) {
            result = "명언 데이터 빌드 중 오류가 발생했습니다: " + e.getMessage();
            return result;
        }
    }

    public static void makeJsonFile() {
        String absolutePath = "./db/wiseSaying/";
        String result = "";
        try {
            for(WiseSaying wiseSaying : WiseSayingList) {
                FileOutputStream fileOutputStream = new FileOutputStream(absolutePath+wiseSaying.getId()+".json");
                String word = Util.jsonBuilder(wiseSaying);
                byte b[] = word.getBytes();
                fileOutputStream.write(b);
                fileOutputStream.close();
            }
            FileOutputStream fileOutputStream = new FileOutputStream(absolutePath+"lastId.txt");
            String word = currentLastQuoteId.toString();
            byte b[] = word.getBytes();
            fileOutputStream.write(b);
            fileOutputStream.close();

        } catch (Exception e) {
        }
    }

    public static void CurrentLastQuoteIdPlus() {
        currentLastQuoteId++;
    }

    public static String addWiseSayingList(WiseSaying wiseSaying) {
        WiseSayingList.add(wiseSaying);
        return "명언이 등록되었습니다.";
    }
}