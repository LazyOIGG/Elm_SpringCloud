package ynu.edu.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ynu.edu.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByUserIdAndPassword(String userId, String password);

    boolean existsByUserId(String userId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.userId = :userId")
    int countByUserId(@Param("userId") String userId);
}
