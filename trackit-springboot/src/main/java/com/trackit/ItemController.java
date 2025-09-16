package com.trackit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "http://localhost:5173")
public class ItemController {
    @Autowired
    private ItemRepository repo;

    @GetMapping("/")
    public List<Item> getAll() {
        System.out.println(repo.findAll());
        return repo.findAll();
    }

    @PostMapping("/")
    public Item add(@RequestBody Item item) {
        System.out.println(item);
        return repo.save(item);
    }

    @PutMapping("/{id}")
    public Item updateStatus(@PathVariable int id, @RequestBody Item item) {
        return repo.updateStatus(id, item.getStatus());
    }

    @PutMapping("/{id}/retrieved")
    public Item markRetrieved(@PathVariable int id) {
        return repo.updateStatus(id, "retrieved");
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        repo.delete(id);
    }
    @GetMapping("/{id}/history")
public List<ItemHistory> getHistory(@PathVariable int id) {
    return repo.getHistory(id);
}
@GetMapping("/history")
public List<ItemHistory> getAllHistory() {
    return repo.getAllHistory();
}
}
