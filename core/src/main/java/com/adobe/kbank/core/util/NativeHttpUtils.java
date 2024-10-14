package com.adobe.kbank.core.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("all")
public class NativeHttpUtils {
	private static final Logger LOGGER = LoggerFactory.getLogger(NativeHttpUtils.class);

	public static String executePOST(Map<String, String> headers, Map<String, String> paramsMap, String url, String contentType) {
		HttpURLConnection conn = null;
		String response = "";
		try {
			
			URL urlObj = new URL(url);
			
			StringBuilder postData = new StringBuilder();
			int i=1;
	        for (Map.Entry<String,String> param : paramsMap.entrySet()) {		        	
	            postData.append(URLEncoder.encode(param.getKey(), "UTF-8"));
	            postData.append('=');
	            postData.append(URLEncoder.encode(param.getValue(), "UTF-8"));
	            if(i != paramsMap.size()){
	        		 postData.append('&');	        		 
	        	}
	            i++;
	        }
	        byte[] postDataBytes = postData.toString().getBytes("UTF-8");

	        conn = (HttpURLConnection)urlObj.openConnection();
	        conn.setRequestMethod("POST");
	        for (Map.Entry<String, String> entry : headers.entrySet()) {
	        	conn.setRequestProperty(entry.getKey(), entry.getValue());
			}
	        conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));
	        conn.setRequestProperty("Content-Type", contentType);
	        conn.setDoOutput(true);
	        conn.getOutputStream().write(postDataBytes);

	        Reader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

	        StringBuilder sb = new StringBuilder();
	        for (int c; (c = in.read()) >= 0;)
	            sb.append((char)c);
	        response = sb.toString();
			
		} catch (Exception e) {
			LOGGER.error("Error in execute POST ",e);
		}
		finally {
			if(null!=conn)
				conn.disconnect();
		}
		return response;
	}
	
	
	public static String executePOST(Map<String, String> headers, String payload, String url) {
		HttpURLConnection conn = null;
		String response = "";
		try {
			
			URL urlObj = new URL(url);
			
	        byte[] postDataBytes = payload.getBytes("UTF-8");

	        conn = (HttpURLConnection)urlObj.openConnection();
	        conn.setRequestMethod("POST");
	        for (Map.Entry<String, String> entry : headers.entrySet()) {
	        	conn.setRequestProperty(entry.getKey(), entry.getValue());
			}
	        conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));
	        conn.setDoOutput(true);
	        conn.getOutputStream().write(postDataBytes);

	        Reader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

	        StringBuilder sb = new StringBuilder();
	        for (int c; (c = in.read()) >= 0;)
	            sb.append((char)c);
	        response = sb.toString();
			
		} catch (Exception e) {
			LOGGER.error("Error in execute POST ",e);
		}
		finally {
			if(null!=conn)
				conn.disconnect();
		}
		return response;
	}
	
	public static String executeGET(Map<String, String> headers, String url, String contentType) {
		String response = "";
		HttpURLConnection conn = null;
		try {
			URL urlObj = new URL(url);
			
	        conn = (HttpURLConnection)urlObj.openConnection();
	        conn.setRequestMethod("GET");
	        conn.setRequestProperty("Content-type",contentType);
	        for (Map.Entry<String, String> entry : headers.entrySet()) {
	        	conn.setRequestProperty(entry.getKey(), entry.getValue());
			}
	        conn.setDoOutput(true);	       
	        Reader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

	        StringBuilder sb = new StringBuilder();
	        for (int c; (c = in.read()) >= 0;)
	            sb.append((char)c);

	        response = sb.toString();			
		} catch (Exception e) {
			LOGGER.error("Error in execute GET ",e);
		}
		finally {
			if(null!=conn)
				conn.disconnect();
		}		
		return response;
		
	}
	
	public static String executeGET(Map<String, String> headers, Map<String, String> queryMap, String url, String contentType) {
		String response = "";
		HttpURLConnection conn = null;
		try {
			StringBuilder result = new StringBuilder();
			 
	        for (Map.Entry<String, String> entry : queryMap.entrySet()) {
	          result.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
	          result.append("=");
	          result.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
	          result.append("&");
	        }
	 
	        String resultString = result.toString();
	       
	          
			URL urlObj = new URL(url);
			
	        conn = (HttpURLConnection)urlObj.openConnection();
	        conn.setRequestMethod("GET");
	        conn.setRequestProperty("Content-type",contentType);
	        for (Map.Entry<String, String> entry : headers.entrySet()) {
	        	conn.setRequestProperty(entry.getKey(), entry.getValue());
			}
	        conn.setDoOutput(true);	  
	        DataOutputStream out = new DataOutputStream(conn.getOutputStream());
	        out.writeBytes(resultString.length() > 0 ? resultString.substring(0, resultString.length() - 1): resultString);
	        out.flush();
	        out.close();
	        Reader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

	        StringBuilder sb = new StringBuilder();
	        for (int c; (c = in.read()) >= 0;)
	            sb.append((char)c);
	        
	        response = sb.toString();
			
		} catch (Exception e) {
			LOGGER.error("Error in execute Get",e);
		}
		finally {
			if(null!=conn)
				conn.disconnect();
		}	
		return response;
		
	}

	public static String executeGET(Map<String, String> headers, String url) {
		String response = "";
		HttpURLConnection conn = null;
		try {
			URL urlObj = new URL(url);
			conn = (HttpURLConnection)urlObj.openConnection();
			conn.setRequestMethod("GET");
			// conn.setRequestProperty("Content-type", contentType);
			for (Map.Entry<String, String> entry : headers.entrySet())
				conn.setRequestProperty(entry.getKey(), entry.getValue());
			conn.setDoOutput(true);
			Reader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
			StringBuilder sb = new StringBuilder();
			int c;
			while ((c = in.read()) >= 0)
				sb.append((char)c);
			response = sb.toString();
		} catch (Exception e) {
			//  LOGGER.error("Error in execute GET ", e);
		} finally {
			if (null != conn)
				conn.disconnect();
		}
		return response;
	}
	
	
}