package org.example.profile.controller;

import jakarta.websocket.server.PathParam;
import lombok.AllArgsConstructor;
import org.example.profile.dto.request.InforRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.PaginationResponse;
import org.example.profile.dto.response.UserReponse;
import org.example.profile.dto.response.UserStatisticsResponse;
import org.example.profile.entity.User;
import org.example.profile.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    UserService userService;

    @GetMapping()
    public ApiResponse<PaginationResponse<UserReponse>> getAll(
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "fullname", required = false) String fullname,
            @RequestParam(value = "roleId", required = false) Integer roleId) {

        return userService.getAllBy(fullname, roleId, size, page);
    }

    @PutMapping("/{id}")
    public ApiResponse<UserReponse> update(@PathVariable("id") Integer id, @RequestBody InforRequest inforRequest) {
        // Gọi service để cập nhật thông tin người dùng
        return userService.update(id, inforRequest);
    }

    @GetMapping("/statistics")
    public ApiResponse<UserStatisticsResponse> getUserStatistics() {
        return userService.getUserStatistics();
    }
}