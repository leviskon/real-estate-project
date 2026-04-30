package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from users where id = :userId and (not is_deleted)"
    )
    Optional<User> customFindById(@Param("userId") Long userId);

    @Query(
            nativeQuery = true,
            value = "select * from users where email = :userEmail and (not is_deleted)"
    )
    Optional<User> findByEmail(@Param("userEmail") String userEmail);

    @Query(
            nativeQuery = true,
            value = "select * from users where (not is_deleted) and ((role is not null) and (role != 'ADMIN'))"
    )
    Page<User> customFindAllForAdmin(Pageable pageable);

    @Query(
            nativeQuery = true,
            value = "select * from users where (not is_deleted) and ((role is not null) and (role != 'ADMIN') and (role != 'HEAD'))"
    )
    Page<User> customFindAllRealtors(Pageable pageable);

    @Query(
            nativeQuery = true,
            value = "select * from users where (not is_deleted) and ((role is not null) and (role != 'ADMIN') and (role != 'HEAD'))"
    )
    List<User> customFindAllRealtors();
}
