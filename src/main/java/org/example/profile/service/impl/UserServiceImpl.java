package org.example.profile.service.impl;

import lombok.AllArgsConstructor;
import org.example.profile.dto.request.InforRequest;
import org.example.profile.dto.request.UserRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.PaginationResponse;
import org.example.profile.dto.response.UserReponse;
import org.example.profile.dto.response.UserStatisticsResponse;
import org.example.profile.entity.User;
import org.example.profile.mapper.UserMapper;
import org.example.profile.repository.UserRepository;
import org.example.profile.service.UserService;
import org.example.profile.specificaion.UserSpecificaion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    UserRepository userRepository;
    UserMapper userMapper;

    @Override
    public ApiResponse<List<UserReponse>> getAll() {
        List<UserReponse> userResponses = userRepository.findAllUserReponses();
        return new ApiResponse<>(200, "Find user thành công", userResponses);
    }

    @Override
    public ApiResponse<UserReponse> save(Integer id) {
        return null;
    }

    @Override
    public ApiResponse<UserReponse> update(Integer id, InforRequest userRequest) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setId(id);
            // Cập nhật các trường được yêu cầu
            user.setUsername(userRequest.getUsername());
            user.setFullName(userRequest.getFullName());
            user.setAddress(userRequest.getAddress());
            user.setDateOfBirth(userRequest.getDateOfBirth());
            user.setPhoneNumber(userRequest.getPhoneNumber());
            // Lưu lại thông tin user
            User userSave = userRepository.save(user);

            // Map entity sang DTO
            UserReponse userReponse = userMapper.toResponse(userSave);

            return new ApiResponse<>(200, "Cập nhật user thành công", userReponse);
        }
        return new ApiResponse<>(404, "User không tồn tại", null);
    }

    @Override
    public ApiResponse<UserReponse> delete() {
        return null;
    }

    @Override
    public ApiResponse<PaginationResponse<UserReponse>> getAllBy(String fullname, Integer roleId, Integer size,
            Integer page) {
        Specification<User> spec = UserSpecificaion.findBy(fullname, roleId);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(spec, pageable);

        List<UserReponse> users = userPage.getContent().stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());

        PaginationResponse<UserReponse> paginationResponse = PaginationResponse.<UserReponse>builder()
                .content(users)
                .pageNumber(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .build();

        return new ApiResponse<>(200, "Tìm kiếm người dùng thành công", paginationResponse);
    }

    @Override
    public ApiResponse<UserStatisticsResponse> getUserStatistics() {
        try {
            long totalUsers = userRepository.countAllUsers();
            long adminCount = userRepository.countAdminUsers();
            long customerCount = userRepository.countCustomerUsers();

            UserStatisticsResponse statistics = new UserStatisticsResponse(
                    totalUsers,
                    adminCount,
                    customerCount);

            return new ApiResponse<>(200, "Lấy thống kê người dùng thành công", statistics);
        } catch (Exception e) {
            return new ApiResponse<>(500, "Lỗi khi lấy thống kê: " + e.getMessage(), null);
        }
    }
}
