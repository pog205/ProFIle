package org.example.profile.service;

import org.example.profile.dto.request.InforRequest;
import org.example.profile.dto.request.UserRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.PaginationResponse;
import org.example.profile.dto.response.UserReponse;
import org.example.profile.dto.response.UserStatisticsResponse;
import org.example.profile.entity.User;

import java.util.List;

public interface UserService {
    public ApiResponse<List<UserReponse>> getAll();

    public ApiResponse<UserReponse> save(Integer id);

    public ApiResponse<UserReponse> update(Integer id, InforRequest inforRequest);

    ApiResponse<UserReponse> delete();

    public ApiResponse<PaginationResponse<UserReponse>> getAllBy(String fullname, Integer roleId, Integer size,
            Integer page);

    ApiResponse<UserStatisticsResponse> getUserStatistics();
}
