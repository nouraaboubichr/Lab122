package com.example.user.service;
import com.example.user.model.User;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
public class UserStore {
  private final Map<Long, User> records = new ConcurrentHashMap<>();
  private final AtomicLong ids = new AtomicLong(1);
  public List<User> list() { return records.values().stream().sorted(Comparator.comparing(User::id)).toList(); }
  public User find(long id) { return records.get(id); }
  public User create(User input) {
    User result = new User(ids.getAndIncrement(), input.name(), input.email());
    records.put(result.id(), result);
    return result;
  }
}
