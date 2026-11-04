package com.m2e.authetication.util;

import com.iwebpp.crypto.TweetNaclFast;
import com.iwebpp.crypto.TweetNaclFast.Box;
import com.iwebpp.crypto.TweetNaclFast.Box.KeyPair;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Base64;

@Service
@Slf4j
public class EncryptedData {
	
	public static EncryptedData encryptBEMobile(byte[] pubKey,byte[] BESecretKey, String msg) {
		log.info(" Encrypte ::" + msg);
		byte[] msgArr = msg.getBytes(StandardCharsets.UTF_8);
		byte[] nonce = TweetNaclFast.randombytes(Box.nonceLength);
		Box box = new Box(pubKey, BESecretKey);
		byte[] encrypted = box.box(msgArr, nonce);
		String nonce64 = Base64.getEncoder().encodeToString(nonce);
		String ephemPubKey64 = Base64.getEncoder().encodeToString(pubKey);
		String encrypted64 = Base64.getEncoder().encodeToString(encrypted);
		return new EncryptedData(nonce64, ephemPubKey64, encrypted64,null);
	}
	
	
	public static EncryptedData encryptBE(byte[] pubKey,byte[] BESecretKey, String msg) {
		KeyPair BEKeys = Box.keyPair_fromSecretKey(BESecretKey);
		KeyPair FEKeys = Box.keyPair();
		byte[] msgArr = msg.getBytes(StandardCharsets.UTF_8);
		byte[] nonce = TweetNaclFast.randombytes(Box.nonceLength);
		log.info("response ::"+msg);
		/*log.info("besecretKey ::"+Base64.getEncoder().encodeToString(BEKeys.getSecretKey()));
		log.info("bepublicKey ::"+Base64.getEncoder().encodeToString(BEKeys.getPublicKey()));
		log.info("fesecretKey ::"+Base64.getEncoder().encodeToString(FEKeys.getSecretKey()));
		log.info("fepublicKey ::"+Base64.getEncoder().encodeToString(FEKeys.getPublicKey()));*/
		Box box = new Box(pubKey, BEKeys.getSecretKey());
		byte[] encrypted = box.box(msgArr, nonce);
		
		String nonce64 = Base64.getEncoder().encodeToString(nonce);
		String ephemPubKey64 = Base64.getEncoder().encodeToString(BEKeys.getPublicKey());
		String encrypted64 = Base64.getEncoder().encodeToString(encrypted);
		String fesecretKey = Base64.getEncoder().encodeToString(FEKeys.getSecretKey());
		return new EncryptedData(nonce64, ephemPubKey64, encrypted64,fesecretKey);
	}
	
	public static byte[] padding (Integer encodedLength, byte[] message) {
	  Integer paddingZero = 32 + encodedLength;
	  Integer n = paddingZero - message.length;
	  byte[] zeroCt = new byte[paddingZero];
	  for (int i = 0; i < paddingZero; i++) {
	    if (i < n) zeroCt[i] = 0;
	    else zeroCt[i] = message[i - n];
	  }
	  return zeroCt;
	}

	public static EncryptedData encrypt(byte[] pubKey, byte[] priKey, String msg, String fePubKey) {
		Timestamp timestamp = new Timestamp(System.currentTimeMillis());
		log.info("encryptData time :: " + timestamp);
		log.info(" Encrypting msg ::" + msg);
		byte[] msgArr = msg.getBytes(StandardCharsets.UTF_8);
		byte[] nonce = TweetNaclFast.randombytes(24);
		TweetNaclFast.Box box = new TweetNaclFast.Box(pubKey, priKey);
		byte[] encrypted = box.box(msgArr, nonce);
		String nonce64 = Base64.getEncoder().encodeToString(nonce);
		String ephemPubKey64 = fePubKey;
		String encrypted64 = Base64.getEncoder().encodeToString(encrypted);
		return new EncryptedData(nonce64, ephemPubKey64, encrypted64);
	}

	public EncryptedData() {

	}
	
	public EncryptedData(String nonce, String ephemPubKey, String encrypted,String fesecretKey) {
		this.nonce = nonce;
		this.ephemPubKey = ephemPubKey;
		this.encrypted = encrypted;
		this.fesecretKey = fesecretKey;
	}

	public EncryptedData(String nonce, String ephemPubKey, String encrypted) {
		this.nonce = nonce;
		this.ephemPubKey = ephemPubKey;
		this.encrypted = encrypted;
	}

	public String nonce;
	public String ephemPubKey;
	public String encrypted;
	public String fesecretKey;
}
