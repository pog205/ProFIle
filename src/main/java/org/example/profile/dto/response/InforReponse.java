package org.example.profile.dto.response;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InforReponse {
    private Integer id;
    private String username;
    private String email;
    private String fullName;
    private Integer age;
    private String address;
    private String phoneNumber;
    private LocalDate dateOfBirth; // Ngày tháng năm sinh
    private Long createdAt; // Thời gian tạo (timestamp)
    private Boolean gender; // Giới tính: true = Nam, false = Nữ

    public InforReponse(Integer id, String username, String email, String fullName, String address, String phoneNumber,
            LocalDate dateOfBirth, Long createdAt, Boolean gender) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.age = (dateOfBirth != null) ? Period.between(dateOfBirth, LocalDate.now()).getYears() : null;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.createdAt = createdAt;
        this.gender = gender;
    }
}
