package example.userapi;

import com.example.api.UsersApi;

import com.example.api.UsersApi;
import com.example.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class UserController implements UsersApi {

    private final Map<Long, User> userStorage = new ConcurrentHashMap<>();
    private final AtomicLong userIdGenerator = new AtomicLong(1);

    @Override
    public ResponseEntity<UserList> _getUsers(Integer page, Integer size) {
        page = (page != null) ? page : 0;
        size = (size != null) ? size : 10;

        List<User> allUsers = new ArrayList<>(userStorage.values());
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, allUsers.size());

        List<User> pageUsers = (fromIndex < allUsers.size())
                ? allUsers.subList(fromIndex, toIndex)
                : new ArrayList<>();

        UserList userList = new UserList();
        userList.setContent(pageUsers);
        userList.setTotalElements((long) allUsers.size());
        userList.setTotalPages((int) Math.ceil((double) allUsers.size() / size));
        userList.setCurrentPage(page);
        userList.setPageSize(size);

        return ResponseEntity.ok(userList);
    }

    @Override
    public ResponseEntity<User> _createUser(CreateUserRequest createUserRequest) {
        User user = new User();
        user.setId(userIdGenerator.getAndIncrement());
        user.setEmail(createUserRequest.getEmail());
        user.setFirstName(createUserRequest.getFirstName());
        user.setLastName(createUserRequest.getLastName());
        user.setPhoneNumber(createUserRequest.getPhoneNumber());
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());

        userStorage.put(user.getId(), user);

        return ResponseEntity.status(201).body(user);
    }

    @Override
    public ResponseEntity<User> _getUserById(Long userId) {
        User user = userStorage.get(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @Override
    public ResponseEntity<User> _updateUser(Long userId, UpdateUserRequest updateUserRequest) {
        User existingUser = userStorage.get(userId);
        if (existingUser == null) {
            return ResponseEntity.notFound().build();
        }

        if (updateUserRequest.getEmail() != null) {
            existingUser.setEmail(updateUserRequest.getEmail());
        }
        if (updateUserRequest.getFirstName() != null) {
            existingUser.setFirstName(updateUserRequest.getFirstName());
        }
        if (updateUserRequest.getLastName() != null) {
            existingUser.setLastName(updateUserRequest.getLastName());
        }
        if (updateUserRequest.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(updateUserRequest.getPhoneNumber());
        }

        existingUser.setUpdatedAt(OffsetDateTime.now());
        userStorage.put(userId, existingUser);

        return ResponseEntity.ok(existingUser);
    }

    @Override
    public ResponseEntity<Void> _deleteUser(Long userId) {
        if (!userStorage.containsKey(userId)) {
            return ResponseEntity.notFound().build();
        }

        userStorage.remove(userId);
        return ResponseEntity.noContent().build();
    }
}
