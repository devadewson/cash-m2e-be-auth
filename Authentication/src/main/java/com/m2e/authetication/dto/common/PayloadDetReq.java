package com.m2e.authetication.dto.common;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PayloadDetReq {

	private String cipherText;
	private String nonce;
	private String publicKey;

}
