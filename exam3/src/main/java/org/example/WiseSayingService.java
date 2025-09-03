package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WiseSayingService {

    private final WiseSayingRepository repo;

    public WiseSayingService(WiseSayingRepository repo) {
        this.repo = repo;
    }

    public int create(String content, String author) {
        int id = repo.nextId();
        WiseSaying ws = new WiseSaying(id, content, author);
        repo.save(ws);
        return id;
    }

    public List<WiseSaying> findAll() {
        return repo.findAll();
    }

    public List<WiseSaying> findAllSortedDesc() {
        List<WiseSaying> list = new ArrayList<>(repo.findAll());
        list.sort(Comparator.comparingInt(WiseSaying::getId).reversed());
        return list;
    }

    public WiseSaying findById(int id) {
        return repo.findById(id);
    }

    public boolean deleteById(int id) {
        return repo.deleteById(id);
    }

    public boolean updateById(int id, String content, String author) {
        WiseSaying cur = repo.findById(id);
        if (cur == null) return false;
        cur.setContent(content);
        cur.setAuthor(author);
        repo.save(cur);
        return true;
    }

    public void buildDataJson() {
        List<WiseSaying> list = new ArrayList<>(repo.findAll());
        list.sort(Comparator.comparingInt(WiseSaying::getId));
        repo.writeDataJson(list);
    }
}