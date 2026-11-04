package com.m2e.authetication.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(
        name = "Login Request",
        description = "Schema to hold Login Request Information M2E Single Sign On"
)
public class LoginRequestDto {
    @NotNull(message = "corpId cannot be empty") @NotBlank(message = "corpId cannot be blank")
    @Schema(
            description = "Login CorpId", example = "VENKICORP"
    )
    private String corpId;
    @NotNull(message = "userId cannot be empty") @NotBlank(message = "userId cannot be blank")
    @Schema(
            description = "Login UserId", example = "VENKISUPER"
    )
    private String userId;
    @NotBlank(message = "password cannot be blank") @NotNull(message = "password cannot be empty")
    @Schema(
            description = "Login Password", example = "Asdqwe1@3"
    )
    private String password;
    @NotBlank(message = "nonce cannot be blank") @NotNull(message = "nonce cannot be empty")
    @Schema(
            description = "Nonce for password", example = "BAC22B1FDAEFCCC73AD501CAB16B"
    )
    private String nonce;
    @Schema(
            description = "Length of the password", example = "9"
    )
    @NotBlank(message = "pinLength cannot be blank") @NotNull(message = "pinLength cannot be empty")
    private String pinLength;
}
