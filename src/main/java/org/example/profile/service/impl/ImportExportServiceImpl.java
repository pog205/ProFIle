package org.example.profile.service.impl;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import lombok.AllArgsConstructor;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.profile.dto.request.ExportRequest;
import org.example.profile.dto.request.RegisterRequest;
import org.example.profile.dto.response.ApiResponse;
import org.example.profile.entity.User;
import org.example.profile.repository.UserRepository;
import org.example.profile.service.AuthService;
import org.example.profile.service.ImportExportService;
import org.example.profile.specificaion.UserSpecificaion;
import org.example.profile.service.EmailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class ImportExportServiceImpl implements ImportExportService {
    AuthService authService;
    UserRepository userRepository;
    EmailService emailService; // Thêm này

    // Method để tạo mật khẩu ngẫu nhiên
    private String generateRandomPassword() {
        String chars = "1234567890";
        Random random = new Random();
        StringBuilder password = new StringBuilder();

        // Tạo mật khẩu 12 ký tự
        for (int i = 0; i < 6; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        return password.toString();
    }

    @Override
    public ApiResponse<?> importUsersFromExcel(String filePath) {
        try {
            FileInputStream fileInputStream = new FileInputStream(filePath);
            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);

            // Kiểm tra header - chỉ cần userName và email
            Row headerRow = sheet.getRow(0);
            if (headerRow == null
                    || !"userName".equalsIgnoreCase(headerRow.getCell(0).getStringCellValue())
                    || !"email".equalsIgnoreCase(headerRow.getCell(1).getStringCellValue())) {
                workbook.close();
                return new ApiResponse<>(400,
                        "Header không đúng định dạng! Phải là: userName, email (mật khẩu sẽ được tạo tự động)", null);
            }

            List<String> skippedEmails = new ArrayList<>();
            int successCount = 0;

            for (Row row : sheet) {
                if (row.getRowNum() == 0)
                    continue;

                String email = row.getCell(1).getStringCellValue();
                String userName = row.getCell(0).getStringCellValue();

                // Kiểm tra email đã tồn tại
                if (userRepository.existsByEmail(email)) {
                    skippedEmails.add("Dòng " + (row.getRowNum() + 1) + ": " + email + " đã tồn tại");
                    continue;
                }

                // Tạo mật khẩu ngẫu nhiên
                String randomPassword = generateRandomPassword();

                RegisterRequest registerRequest = new RegisterRequest();
                registerRequest.setUserName(userName);
                registerRequest.setEmail(email);
                registerRequest.setPassword(randomPassword);

                System.out.println("Tạo tài khoản cho " + email + " với mật khẩu: " + randomPassword);

                ApiResponse<?> response = authService.signup(registerRequest);
                if (response.getStatus() != 200) {
                    workbook.close();
                    return new ApiResponse<>(500,
                            "Lỗi tại dòng " + (row.getRowNum() + 1) + ": " + response.getMessage(), null);
                }

                // Gửi email thông báo tài khoản đã được tạo với mật khẩu
                try {
                    emailService.sendAccountCreatedEmail(registerRequest);
                    System.out.println("Đã gửi email thông báo tài khoản cho " + email);
                } catch (Exception emailError) {
                    // Log lỗi nhưng không dừng quá trình import
                    System.err.println("Không thể gửi email cho " + email + ": " + emailError.getMessage());
                }

                successCount++;
            }

            workbook.close();

            String message = "Import thành công " + successCount + " user với mật khẩu ngẫu nhiên";
            if (!skippedEmails.isEmpty()) {
                message += ". Bỏ qua " + skippedEmails.size() + " email đã tồn tại: "
                        + String.join(", ", skippedEmails);
            }
            message += ". Mật khẩu đã được gửi qua email cho từng user.";

            return new ApiResponse<>(200, message, null);
        } catch (Exception e) {
            return new ApiResponse<>(500, e.getMessage(), null);
        }
    }

    @Override
    public ApiResponse<?> exportUsersToExcel(String fullname, Integer roleId, Integer size, Integer page)
            throws IOException {

        // Debug parameters
        System.out.println("Export parameters - fullname: " + fullname + ", roleId: " + roleId +
                ", size: " + size + ", page: " + page);

        Specification<User> spec = UserSpecificaion.findBy(fullname, roleId);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(spec, pageable);

        if (userPage.isEmpty()) {
            return new ApiResponse<>(400, "Không có user nào phù hợp để export", null);
        }

        // Debug user count
        System.out.println("Found " + userPage.getNumberOfElements() + " users to export");

        // Tạo workbook và sheet với proper Excel format
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Users");

        // Create header style - Tạo style formatting cho header row
        CellStyle headerStyle = workbook.createCellStyle(); // Line 141: Tạo CellStyle object để định dạng cell
        Font headerFont = workbook.createFont(); // Line 142: Tạo Font object để thiết lập font chữ
        // khai báo font cho header
        headerFont.setBold(true); // Set font đậm cho header
        headerFont.setFontHeightInPoints((short) 12); // Set kích thước font là 12pt
        headerStyle.setFont(headerFont); // Áp dụng font vào CellStyle
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); // Line 151: Set màu nền xám 25%
                                                                                      // cho header
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND); // Line 152: Set pattern fill là solid (đặc) cho
                                                                      // background

        // Tạo header row
        Row headerRow = sheet.createRow(0); // Line 155: Tạo row đầu tiên (index 0) làm header row
        String[] headers = { "ID", "UserName", "Email", "FullName", "PhoneNumber", "CreatedAt" };

        for (int i = 0; i < headers.length; i++) { // Line 161: Vòng lặp qua từng column header
            Cell cell = headerRow.createCell(i); // Line 162: Tạo cell tại vị trí column i
            // áp dòng theo value
            cell.setCellValue(headers[i]); // Line 163: Set giá trị text cho cell từ mảng headers
            cell.setCellStyle(headerStyle); // Line 164: Áp dụng style (font đậm + màu nền) cho cell
        } // Line 165: Kết thúc vòng lặp tạo header
          // Line 166: Kết thúc việc tạo header row hoàn chỉnh
          // tạo hàng đầu tiên
          // Thêm dữ liệu với proper null handling
        int rowNum = 1;
        for (User user : userPage) {
            Row row = sheet.createRow(rowNum++);

            // Handle ID properly
            Cell idCell = row.createCell(0);
            if (user.getId() != null) {
                idCell.setCellValue(user.getId());
            } else {
                idCell.setCellValue("");
            }

            // Handle other fields
            row.createCell(1).setCellValue(user.getUsername() != null ? user.getUsername() : "");
            row.createCell(2).setCellValue(user.getEmail() != null ? user.getEmail() : "");
            row.createCell(3).setCellValue(user.getFullName() != null ? user.getFullName() : "");
            row.createCell(4).setCellValue(user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
            row.createCell(5).setCellValue(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
        }

        // Auto-size columns for better presentation - Tự động điều chỉnh độ rộng cột
        for (int i = 0; i < headers.length; i++) { // Line 177: Vòng lặp qua từng column trong Excel
            sheet.autoSizeColumn(i); // Line 178: Tự động điều chỉnh độ rộng cột theo nội dung dài nhất
            // Add some padding - Thêm khoảng trống để dễ đọc
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000); // Line 180: Thêm 1000 units padding vào độ rộng
                                                                     // hiện tại
        } // Line 181: Kết thúc việc điều chỉnh độ rộng cho tất cả các cột

        // Tạo tên file động với proper format
        StringBuilder fileName = new StringBuilder("users_export");

        // Thêm fullname vào tên file nếu có (fix: sử dụng actual fullname)
        if (fullname != null && !fullname.trim().isEmpty()) {
            String cleanName = fullname.trim().replaceAll("[^a-zA-Z0-9]", "_");
            fileName.append("_").append(cleanName);
        }

        // Thêm role vào tên file nếu có
        if (roleId != null) {
            if (roleId == 1) {
                fileName.append("_admin");
            } else if (roleId == 2) {
                fileName.append("_customer");
            } else {
                fileName.append("_role").append(roleId);
            }
        }

        // Thêm pagination info
        fileName.append("_page").append(page + 1)
                .append("_size").append(size);

        // Thêm số lượng user được export (fix: sử dụng actual count)
        fileName.append("_exported").append(userPage.getNumberOfElements());

        // Thêm timestamp cho unique filename
        fileName.append("_").append(java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));

        fileName.append(".xlsx");

        // Tạo file Excel với proper error handling
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            byte[] fileBytes = outputStream.toByteArray();

            // Debug file size
            System.out.println("Generated Excel file size: " + fileBytes.length + " bytes");
            System.out.println("Generated filename: " + fileName.toString());

            // Validate file is not empty
            if (fileBytes.length == 0) {
                throw new IOException("Generated Excel file is empty");
            }

            ExportRequest exportRequest = new ExportRequest();
            exportRequest.setFileExport(fileBytes);
            exportRequest.setNameFile(fileName.toString());

            System.out.println("Export request created successfully");

            return new ApiResponse<>(200,
                    "Export thành công " + userPage.getNumberOfElements() + " users - File: " + fileName.toString(),
                    exportRequest);

        } catch (IOException e) {
            System.err.println("Error writing Excel file: " + e.getMessage());
            throw e;
        } finally {
            try {
                workbook.close();
                outputStream.close();
            } catch (IOException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
}
