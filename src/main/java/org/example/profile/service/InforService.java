package org.example.profile.service;

import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.InforReponse;

public interface InforService {
    ApiResponse<InforReponse> infor(Integer id);
}
