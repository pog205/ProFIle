package org.example.profile.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_fullName", columnList = "fullName"),
        @Index(name = "idx_phoneNumber", columnList = "phoneNumber"),
        @Index(name = "idx_role_id", columnList = "role_id")
})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    private String fullName;

    private Boolean gender; // true = Nam, false = Nữ

    private String address;

    private String phoneNumber;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    private LocalDate dateOfBirth; // Ngày tháng năm sinh

    private Long createdAt; // Thời gian tạo (timestamp)
    private Integer createdBy; // Người tạo

    private Long updatedAt; // Thời gian cập nhật (timestamp)
    private Integer updatedBy; // Người cập nhật

    private Boolean status;

    // Hàm tính tuổi dựa trên ngày sinh
    public Integer getAge() {
        if (dateOfBirth == null) {
            return null;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }


}
