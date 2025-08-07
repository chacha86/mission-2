package org.example;

import org.example.enums.LevelSet;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Service {
    public static String register(String quote, String author) {
        WiseSaying wiseSaying = new WiseSaying(Repository.currentLastQuoteId + 1, quote, author, true);
        Repository.CurrentLastQuoteIdPlus();
        return Repository.addWiseSayingList(wiseSaying);
    }

    public static String viewQuote() {
        return Repository.viewQuote();
    }

    public static String updateQuote(int level) {
        return Repository.updateQuote(level);
    }

    public static String deleteQuote(int level) {
        return Repository.deleteQuote(level);
    }

    public static String buildQuote() {
        return Repository.buildQuote();
    }

    public static void makeJsonFile() {
        Repository.makeJsonFile();
    }

}