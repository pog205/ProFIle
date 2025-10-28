package org.example.profile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStatisticsResponse {
    private long totalUsers;
    private long adminCount;
    private long customerCount;
}
