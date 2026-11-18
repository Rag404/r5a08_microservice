package iut.r5a08.ms_user.repository;

import iut.r5a08.ms_user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}