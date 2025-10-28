package org.example.profile.service.impl;

import lombok.AllArgsConstructor;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.InforReponse;
import org.example.profile.entity.User;
import org.example.profile.mapper.UserMapper;
import org.example.profile.repository.UserRepository;
import org.example.profile.service.InforService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class InforServiceImpl implements InforService {
    UserRepository userRepository;
    UserMapper userMapper;

    @Override
    public ApiResponse<InforReponse> infor(Integer id) {
        Optional<InforReponse> inforReponse = userRepository.findInforById(id);
        if (inforReponse.isPresent()) {
            return new ApiResponse<>(200, "Thông tin người dùng", inforReponse.get());
        }
        return new ApiResponse<>(404, "Không tìm thấy người dùng", null);
    }
}
