package org.example.profile.controller;

import lombok.AllArgsConstructor;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.service.ImportExportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
@RestController
@AllArgsConstructor
@RequestMapping("/api")
public class ImportExportController {
    ImportExportService importExportService;

    @PostMapping("/import")
    public ApiResponse<?> importUser(@RequestParam String filePath) {

        return importExportService.importUsersFromExcel(filePath);
    }

    @PostMapping("/export")
    public ApiResponse<?> exportUsers(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) Integer roleId,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(defaultValue = "0") Integer page) throws IOException {
        return importExportService.exportUsersToExcel(fullName, roleId, size, page);
    }

}
