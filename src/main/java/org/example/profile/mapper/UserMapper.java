package org.example.profile.mapper;

import org.example.profile.entity.User;
import org.springframework.stereotype.Component;
import org.example.profile.dto.response.InforReponse;
import org.example.profile.dto.response.UserReponse;
import java.util.List;
import java.util.stream.Collectors;
@Component
public class UserMapper {
    public static UserReponse toResponse(User user) {
        if (user == null)
            return null;
        UserReponse res = new UserReponse();
        res.setId(user.getId());
        res.setUsername(user.getUsername());
        res.setEmail(user.getEmail());
        res.setRoleName(user.getRole() != null ? user.getRole().getName().name() : null);
        // Thêm các trường khác nếu cần
        return res;
    }

    public static List<UserReponse> toResponseList(List<User> users) {
        if (users == null)
            return null;
        return users.stream().map(UserMapper::toResponse).collect(Collectors.toList());
    }
    public static InforReponse toInforResponse(User user) {
        if (user == null)
            return null;
        InforReponse res = new InforReponse();
         res.setId(user.getId());
        res.setUsername(user.getUsername());
        res.setEmail(user.getEmail());
        res.setFullName(user.getFullName()); // Map trường fullName
        res.setAge(user.getAge()); // Map trường age
        res.setAddress(user.getAddress()); // Map trường address
        res.setPhoneNumber(user.getPhoneNumber()); // Map trường phoneNumber
        res.setDateOfBirth(user.getDateOfBirth()); // Map trường dateOfBirth
        return res;
    }

   
    
}
