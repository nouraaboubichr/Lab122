package com.example.user.controller;
import com.example.user.model.User;
import com.example.user.service.UserStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserStore store = new UserStore();
  @GetMapping public List<User> getAll() { return store.list(); }
  @GetMapping("/{id}") public User getById(@PathVariable long id) {
    User record = store.find(id);
    if (record == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    return record;
  }
  @PostMapping @ResponseStatus(HttpStatus.CREATED)
  public User create(@RequestBody User input) { return store.create(input); }
}
