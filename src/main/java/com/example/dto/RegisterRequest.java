package com.example.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class RegisterRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String rollNumber;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 64)
    private String password;

    @NotNull
    @Min(1)
    @Max(8)
    private Integer semester;

    @NotBlank
    private String branchCode;

    @Pattern(regexp = "AUTO|R24|OTHER")
    private String regulation;

}