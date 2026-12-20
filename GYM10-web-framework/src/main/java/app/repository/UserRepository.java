package app.repository;

import app.model.User;

import java.util.List;

/**
 * 實作端以 INTERFACES 模式代理，注入點因此必須宣告成本介面；
 * 凡是會被注入端呼叫的方法，都得列在這裡，代理攔不到介面以外的方法。
 */
public interface UserRepository {

    User register(String email, String name, String password);

    User findByEmail(String email);

    User findByEmailAndPassword(String email, String password);

    User findById(int id);

    void update(User user);

    List<User> findAll();

    List<User> findByNameContaining(String keyword);
}
