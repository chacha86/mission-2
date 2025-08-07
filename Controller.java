package org.example;

import org.example.enums.ModSet;

public class Controller {

    private static String processQuoteRegistration(int level) {
        System.out.println("명언을 입력해주세요.");
        String quote = Util.getUserInput();
        System.out.println("명언 :" + quote);

        System.out.println("작가를 입력해주세요.");
        String author = Util.getUserInput();
        System.out.println("작가 :" + author);
        return Service.register(quote, author);
    }

    public static void runWishSay(int level , int mod) {
        if (mod == ModSet.MAIN.getValue()) {
            Util.showAppHeader();
        }

        while(true) {
            System.out.println("다음 명령을 내려주세요.");
            Util.showMenuCommands("1.등록 2.조회 3.수정 4.삭제 5.빌드 6.종료"); // 루프 안에서 매번 출력
            int commandType = -1;
            try{
                commandType = Util.getCommendInput();
            } catch (NullPointerException e){
                continue;
            }
            Util.showUserCommand(commandType);

            switch (commandType) {
                case 1:
                    System.out.println(processQuoteRegistration(level));
                    break;
                case 2:
                    System.out.println(Service.viewQuote());
                    break;
                case 3:
                    Service.updateQuote(level);
                    break;
                case 4:
                    Service.deleteQuote(level);
                    break;
                case 5:
                    Service.buildQuote();
                    break;
                case 6:
                    Util.closeScanner();
                    Service.makeJsonFile();
                    return;
            }
        }
    }
}