package org.example.profile.service;

import org.example.profile.dto.response.ApiResponse;

import java.io.IOException;

public interface ImportExportService {

    ApiResponse<?> importUsersFromExcel(String filePath);

    ApiResponse<?> exportUsersToExcel(String fullname, Integer roleId,Integer size, Integer page) throws IOException;
    
}
