package com.litao.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInforUpdateDto {
        private Integer id;
        private String username;
        private String phone;
        private String email;
        private Character sex;
        private MultipartFile file;
}
