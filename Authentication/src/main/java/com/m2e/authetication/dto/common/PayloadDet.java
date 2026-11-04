package com.m2e.authetication.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayloadDet {
	private String cipherText;
	private String nonce;
	private String publicKey;
}
