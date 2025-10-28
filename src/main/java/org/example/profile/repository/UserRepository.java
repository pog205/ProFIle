package org.example.profile.repository;

import org.example.profile.dto.response.InforReponse;
import org.example.profile.dto.response.UserReponse;
import org.example.profile.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>, JpaSpecificationExecutor<User> {

    Optional<User> findUserByEmail(String email);

    Optional<User> findUserByUsername(String username);

    @Query("""
            SELECT new org.example.profile.dto.response.UserReponse(
                u.id,
                u.username,
                u.email,
                u.fullName,
                u.address,
                u.phoneNumber,
                u.dateOfBirth,
                CAST(r.name AS string),
                u.gender
            )
            FROM User u
            LEFT JOIN u.role r
            """)
    List<UserReponse> findAllUserReponses();

    @Query("""
            SELECT new org.example.profile.dto.response.InforReponse(
                u.id,
                u.username,
                u.email,
                u.fullName,
                u.address,
                u.phoneNumber,
                u.dateOfBirth,
                u.createdAt,
                u.gender
            )
            FROM User u
            WHERE u.id = :id
            """)
    Optional<InforReponse> findInforById(@Param("id") Integer id);

    boolean existsByEmail(String email);

    // Count methods for user statistics
    @Query("SELECT COUNT(u) FROM User u WHERE u.role.id = :roleId")
    Long countByRoleId(@Param("roleId") Integer roleId);

    @Query("SELECT COUNT(u) FROM User u")
    Long countAllUsers();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role.name = 'ADMIN'")
    Long countAdminUsers();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role.name = 'CUSTOMER'")
    Long countCustomerUsers();
}