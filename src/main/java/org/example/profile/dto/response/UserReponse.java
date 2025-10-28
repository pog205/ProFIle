package org.example.profile.dto.response;

import java.time.LocalDate;
import java.time.Period;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserReponse {
    private Integer id;
    private String username;
    private String email;
    private String fullName;
    private Integer age;
    private String address;
    private String phoneNumber;
    private LocalDate dateOfBirth; // Ngày tháng năm sinh
    private String roleName; // Tên vai trò (nếu cần hiển thị vai trò)
    private Boolean gender; // Giới tính: true = Nam, false = Nữ

    public UserReponse(Integer id, String username, String email, String fullName,
            String address, String phoneNumber, LocalDate dateOfBirth,
            String roleName, Boolean gender) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.roleName = roleName;
        this.gender = gender;
        this.age = (dateOfBirth != null) ? Period.between(dateOfBirth, LocalDate.now()).getYears() : null;
    }
}
