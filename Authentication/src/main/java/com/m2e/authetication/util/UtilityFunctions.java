package com.m2e.authetication.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

@Service
@Slf4j
public class UtilityFunctions {

	@Value("${m2e.mobile.secretKey}")
	private String secretKey;

	@Autowired
	ObjectMapper mapper;

	public String padZero(String s, int n) {
		if(null == s) {
			s = "0";
		}
		if(s.contains(".")) {
			s = s.replace(".", "");
		}
		if(s.length() > n) {
			s= s.substring(0,n);
		}
		if("".equals(s)) {
			s = "0";
		}
		return String.format("%0"+n+"d", Integer.parseInt(s));
	}
	
	public String padZeroAlpha(String s, int n) {
		if(null == s) {
			s = "0";
		}
		if(s.length() > n) {
			s= s.substring(0,n);
		}
		if("".equals(s)) {
			s = "0";
		}
		return String.format("%0"+n+"d", s);
	}
	
	public String substringValue(String s, int n) {
		if(null == s) {
			s = "";
		}
		if(s.length() > n) {
			s= s.substring(0,s.length()-n);
		}
		if("".equals(s)) {
			s = "";
		}
		return s;
	}
	
	public String padZeroLong(String s, int n) {
		if(null == s) {
			s = "0";
		}
		if(s.length() > n) {
			s= s.substring(0,n);
		}
		if("".equals(s)) {
			s = "0";
		}
		return String.format("%0"+n+"d", Long.parseLong(s));
	}
	
	public String padRight(String s, int n) {
		if(null == s) {
			s = "";
		}
		if(s.length() > n) {
			s= s.substring(0,n);
		}
		return String.format("%1$-" + n + "s", s);
	}
	
	public String padLeft(String s, int n) {
		if(null == s) {
			s = "";
		}
		if(s.length() > n) {
			s= s.substring(0,n);
		}
		return String.format("%1$" + n + "s", s);
	}	
	
	public String doubleStringValue(double s) {
		DecimalFormat df2 = new DecimalFormat("0.00");
		String total =df2.format(s);
		//System.out.println("before remove . ::"+total);
		total = total.replace(".", "");
		//System.out.println("after remove . ::"+total);
		if(total.equals("000")) {
			total="0";
		}
		return total;
	}
	

	public static String convertyyyyMMdd(Date d ) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    String datereturn = "";
	    datereturn = sdf.format(d);
	    return datereturn;
	    	
	}
	
	public String convertDateFormat(Date d,String format ) {
		SimpleDateFormat sdf = new SimpleDateFormat(format);
	    String datereturn = "";
	    datereturn = sdf.format(d);
	    return datereturn;
	    	
	}
	
	public String mobileNoMasking(String mobileNo) {
		mobileNo = mobileNo.replaceAll("\\d(?=(?:\\D*\\d){4})", "*");
		return mobileNo;
	}
	
	public int getContentLengh(String obj) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		ObjectOutputStream out = null;
		try {
		  out = new ObjectOutputStream(bos);   
		  out.writeObject(obj);
		  out.flush();
		  byte[] yourBytes = bos.toByteArray();
		  return yourBytes.length;
		  
		} catch (IOException e) {
			// TODO Auto-generated catch block

		} finally {
		  try {
		    bos.close();
		  } catch (IOException ex) {
		    // ignore close exception
		  }
		}
		return 0;
	}
	
	public String convertJSONtoString(Object obj) {
		String jsonStr = "";
		//ObjectMapper Obj = new ObjectMapper();
		//log.info("object ::" + obj);
		try {
			// get Organisation object as a json string
			jsonStr = mapper.writeValueAsString(obj);

		}catch (IOException e) {
			log.error("Error: "+e.getStackTrace());
		}
		return jsonStr;
	}
	
	private final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
	 
	private final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	 
	public Date parseDate(String date) {
	    try {
	    	DATE_FORMAT.setTimeZone(TimeZone.getTimeZone("GMT"));
	        return DATE_FORMAT.parse(date);
	    } catch (ParseException e) {
	        throw new IllegalArgumentException(e);
	    }
	}
	 
	public Date parseTimestamp(String timestamp) {
	    try {
	    	DATE_FORMAT.setTimeZone(TimeZone.getTimeZone("GMT"));
	        return DATE_TIME_FORMAT.parse(timestamp);
	    } catch (ParseException e) {
	        throw new IllegalArgumentException(e);
	    }
	}
	
	public static boolean isNumeric(String strNum) {
	    if (strNum == null) {
	        return false;
	    }
	    try {
	        double d = Double.parseDouble(strNum);
	    } catch (NumberFormatException nfe) {
	        return false;
	    }
	    return true;
	}
	
	public String addTwoNumbers(String n1,String n2) {
	    /*StringBuilder sb = new StringBuilder();
	    int carry =0;
	    if(n2 == null) {
	    	n2 = "0";
	    }
	    byte[] nb1; byte[] nb2; 
	    if (n1.length() > n2.length()){
	        nb1 = n1.getBytes();
	        nb2 = n2.getBytes();
	    } else {
	        nb2 = n1.getBytes();
	        nb1 = n2.getBytes();
	    }
	      
	    int maxLen=n1.length()>=n2.length()?n1.length():n2.length();
	    for (int i = 1; i <= maxLen ; i++) {
	        int a = nb1.length-i >= 0 ? nb1[nb1.length-i] - 48 : 0;
	        int b = nb2.length-i >= 0 ? nb2[nb2.length-i] - 48 : 0;        
	        int result = a + b + carry;
	        
	        if (result >= 10){
	            carry = 1;
	            result = result-10;
	        } else {
	            carry = 0;
	        }
	        sb.insert(0, result);
	    }
	    if(carry>0){
	        sb.insert(0, carry);
	    }
	    return sb.toString();*/
		if(n2 == null) {
	    	n2 = "0";
	    }
	    String newNum =  String.format("%.2f",Double.parseDouble(n1)+Double.parseDouble(n2));
	    return newNum;
	}


	public HttpHeaders getHeaders(){
		HttpHeaders headersToken = new HttpHeaders();
		headersToken.add("Accept", "*/*");
		headersToken.add("X-APP-PLATFORM", "convergence-cfo");
		headersToken.setContentType(MediaType.APPLICATION_JSON);
		headersToken.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		return headersToken;
	}

	public <T> HttpHeaders getHeaders(T requestBody, String bearerToken) throws Exception {

		log.info("getHeaders: {}", requestBody.toString());

		// Step 1: Generate timestamp
		String timestamp = Instant.now().toString();

		// Step 2: Generate HMAC signature
		String signature = generateHmacSignature(requestBody.toString(), secretKey);

		HttpHeaders headersToken = new HttpHeaders();
		headersToken.add("x-Signature", signature);
		headersToken.add("x-Timestamp", timestamp);
		headersToken.setContentType(MediaType.APPLICATION_JSON);
		if (bearerToken != null) {
			headersToken.setBearerAuth(bearerToken);
		}
		headersToken.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

		return headersToken;
	}

	public <T> HttpHeaders getMobileHeaders(T requestBody) throws Exception {

		log.info("getMobileHeaders: {}", requestBody.toString());

		// Step 1: Generate timestamp
		String timestamp = Instant.now().toString();

		// Step 2: Generate HMAC signature
		String signature = generateHmacSignature(requestBody.toString(), secretKey);

		HttpHeaders headersToken = new HttpHeaders();
		headersToken.add("x-Signature", signature);
		headersToken.add("x-Timestamp", timestamp);
		headersToken.setContentType(MediaType.APPLICATION_JSON);
		headersToken.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

		return headersToken;
	}
	
	private String generateHmacSignature(String data, String secretKey) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
		mac.init(secretKeySpec);
		byte[] hmacBytes = mac.doFinal(data.getBytes());
		return Base64.getEncoder().encodeToString(hmacBytes);
	}

	public String getRemoteIpAddr(HttpServletRequest httpServletRequest) {
      log.info("Entering get remote IP");

		String clientIp = httpServletRequest.getHeader("X-Forwarded-For");

		if (clientIp == null || clientIp.isEmpty()) {
        log.info("Exiting get remote IP: Getting Remote Address");
			return httpServletRequest.getRemoteAddr();
		}

		try {
			String remoteIp = clientIp.split(",")[0].trim(); // Trim to remove accidental spaces
        log.info("Exiting get remote IP: Retrieved from X-Forwarded-For - {}", remoteIp);
			  return remoteIp;
		} catch (Exception ex) {
        log.error("Exiting get remote IP: Failed to retrieve from X-Forwarded-For - {}", ex.getMessage(), ex);
			  return "";
		}
	}

	public static String maskTransactionRef(String transactionRef){
		if (transactionRef == null || transactionRef.length() <= 4) {
			return transactionRef;
		}

		int lengthToMask = transactionRef.length() - 4;
		String maskedPart = "*".repeat(lengthToMask);
		String visiblePart = transactionRef.substring(lengthToMask);

		return maskedPart + visiblePart;
	}
}
