package org.example.profile.controller;

import jakarta.websocket.server.PathParam;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.dto.response.InforReponse;
import org.example.profile.service.InforService;
import org.example.profile.service.UserService;
import org.example.profile.service.impl.UserServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/infor")
public class InforController {
    InforService inforService;

    @GetMapping("/{id}")
    public ApiResponse<InforReponse> infor(@PathVariable Integer id) {
        return inforService.infor(id);
    }


}
