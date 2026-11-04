package com.m2e.authetication.dto.activateuser;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ActivateUserReqDto {
    @NotNull(message = "idNumber cannot be empty") @NotBlank(message = "idNumber cannot be blank")
    private String idNumber;
    @NotNull(message = "secretQAnswer cannot be empty") @NotBlank(message = "secretQAnswer cannot be blank")
    private String secretQAnswer;
    @NotNull(message = "secretQId cannot be empty") @NotBlank(message = "secretQId cannot be blank")
    private String secretQId;
}
