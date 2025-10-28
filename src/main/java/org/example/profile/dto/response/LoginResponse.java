package org.example.profile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.profile.security.UserDetailsImpl;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginResponse {
   private String token;
   private UserDetailsImpl userService;


}
