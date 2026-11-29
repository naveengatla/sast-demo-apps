package demo.service;

import demo.repository.UserRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> find(String name) {
        return repository.findByName(name);
    }

    public List<Map<String, Object>> listSorted(String sort) {
        return repository.listSorted(sort);
    }

    public List<Map<String, Object>> findSafe(String name) {
        return repository.findByNameSafe(name);
    }
}
