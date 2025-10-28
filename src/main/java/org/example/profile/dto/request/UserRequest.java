package org.example.profile.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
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
}
