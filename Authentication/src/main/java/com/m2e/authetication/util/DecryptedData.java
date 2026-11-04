package com.m2e.authetication.util;

import com.iwebpp.crypto.TweetNaclFast.Box;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

@Service
@Slf4j
public class DecryptedData {
	
	public static DecryptedData decrypt(byte[] pubKey,byte[] secretKey,byte[] nonce, String msg) {
		byte[] boxToOpen = Base64.getDecoder().decode(msg);
	    Box box = new Box(pubKey, secretKey);
	    byte[] decryptedData = box.open(boxToOpen,nonce);
	    if (decryptedData == null) {
	    	return null;
	    }
	    String decrypted64 = new String(decryptedData, StandardCharsets.UTF_8);
	    log.info("Decrypted MSG::> ::"+decrypted64);
	    return new DecryptedData(decrypted64);
	}

	public static DecryptedData decryptMobile(byte[] pubKey, byte[] secretKey, String nonce, String msg,
			String deviceType) {

		byte[] nonceByte = Base64.getDecoder().decode(nonce);
		String newCT;
		if (deviceType.equalsIgnoreCase("ios")) {
			// for ios
			newCT = msg.substring(nonce.length());
		} else {
			// for android
			byte[] CTByte = Base64.getDecoder().decode(msg);
			byte[] encrypted = Arrays.copyOfRange(CTByte, 16, CTByte.length);
			newCT = Base64.getEncoder().encodeToString(encrypted);
		}

		byte[] boxToOpen = Base64.getDecoder().decode(newCT);
		log.info("boxToOpen string ::" + newCT);
		Box box = new Box(pubKey, secretKey);
		byte[] decryptedData = box.open(boxToOpen, nonceByte);
		if (decryptedData == null) {
			return null;
		}
		String decrypted64 = new String(decryptedData, StandardCharsets.UTF_8);
		log.info("decrypted64 ::" + decrypted64);
		return new DecryptedData(decrypted64);
	}

	public DecryptedData() {

	}

	public DecryptedData(String decrypted) {
		this.decrypted = decrypted;
	}

	public String decrypted;

}
