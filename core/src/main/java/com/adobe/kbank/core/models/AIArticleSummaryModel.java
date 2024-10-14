package com.adobe.kbank.core.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.kbank.core.util.NativeHttpUtils;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class AIArticleSummaryModel {

	private final Logger LOGGER = LoggerFactory.getLogger(this.getClass());
	private final String CLIENT_ID = "sv-ai-poc";
	private final String CLIENT_SECRET = "s8e-SbPf9N115qXWfjFLDjSMpnJZT9UMKawK";
	private final String GRANT_TYPE = "authorization_code";
	private final String TOKEN_FIRE_FALL = "https://ims-na1-stg1.adobelogin.com/ims/token/v2";
	private final String CODE = "eyJhbGciOiJSUzI1NiIsIng1dSI6Imltc19uYTEtc3RnMS1rZXktcGFjLTEuY2VyIiwia2lkIjoiaW1zX25hMS1zdGcxLWtleS1wYWMtMSIsIml0dCI6InBhYyJ9.eyJpZCI6InN2LWFpLXBvY19zdGciLCJ0eXBlIjoiYXV0aG9yaXphdGlvbl9jb2RlIiwiY2xpZW50X2lkIjoic3YtYWktcG9jIiwidXNlcl9pZCI6InN2LWFpLXBvY0BBZG9iZUlEIiwiYXMiOiJpbXMtbmExLXN0ZzEiLCJvdG8iOmZhbHNlLCJzY29wZSI6InN5c3RlbSIsImNyZWF0ZWRfYXQiOiIxNjg5MzM0NjkwNzUwIn0.I2iTqcbPfxcoxYLzeJNjtV6_zdhJL44jYEsM13LpRaKXJcXZn7oiz24I8bgvqYIu06jOMtkDrFKnAHRf8kYOnYLDz8w_WnbrnNCg3Imx5-cKtCY15toykT1ldD5iX2kdGqw4jMn2cUSiHeRLu2SibGQKGA6m1utkwf4GEDF-I02Xd42JEZcy7jV5-zaunHp00ClObJHwJ_dJXFS66LE3a3XQSdEYCigB_PTeMsOMHmukunqh5BHhfhYWXFHX0dmZYp07_ZVNABSc5TntcTUax3_a_Mcncez1dHkdqSCzzOtyHmqec00Utj5kX-GFvzm1pD9_L1u55wRgoKgGArekOw";
	
	private String accessToken = "";
	
	@Inject
	private List<String> articlePages;

	private String summary;
	
	@Inject
	@Default(values = {"300"})
	private Long numberOfWords;

	@SlingObject
	ResourceResolver resolver;

	public List<String> getArticlePages() {
		return articlePages;
	}

	public void setArticlePages(List<String> articlePages) {
		this.articlePages = articlePages;
	}

	public String getSummary() {
		accessToken = getFireFallAccessToken();
		StringBuilder sbForSummary = getContentFromPages();
		
		Map<String, String> headers = new HashMap<>();
        headers.put("x-gw-ims-org-id", "lpb-sv");
        headers.put("x-api-key", "lpb-sv");
        headers.put("Authorization", "Bearer "+accessToken);
        headers.put("Content-Type", "application/json");

        JSONObject message = new JSONObject();
        message.put("role", "system");
        message.put("content", "Give me a summary of the article on from given text in approximately "+numberOfWords+ ": ");
        
        JSONArray messagesArray = new JSONArray();
        messagesArray.put(message);
        
        JSONObject llmMetadata = new JSONObject();
        llmMetadata.put("model_name", "gpt-35-turbo");
        llmMetadata.put("llm_type", "azure_chat_openai");
        
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("messages", messagesArray);
        jsonPayload.put("llm_metadata", llmMetadata);
       
        // Make the POST request using NativeHttpUtils
        String response = NativeHttpUtils.executePOST(headers, jsonPayload.toString(), "https://firefall-stage.adobe.io/v1/chat/completions");

        if (isValidJson(response)) {
            try {
                // Parse the response JSON
                JSONObject responseJson = new JSONObject(response);

                // Navigate to "generations" array
                JSONArray generationsArray = responseJson.getJSONArray("generations");

                // Get the first generation object
                JSONArray firstGeneration = generationsArray.getJSONArray(0);
                JSONObject firstGenObject = firstGeneration.getJSONObject(0);

                // Extract the "text" property
                String text = firstGenObject.getString("text");

                // Print or use the extracted text
               LOGGER.info("Summary Text :"+text);
               summary = text;
               
            } catch (JSONException e) {
            	LOGGER.error("JSONException :", e);
            }
        } else {
        	LOGGER.error("Response from Completions in not correct JSON : "+response);
        }
        
        JSONObject responseJson = new JSONObject(response);
        
        // Navigate to "generations" array
        JSONArray generationsArray = responseJson.getJSONArray("generations");
        
        // Get the first generation object
        JSONArray firstGeneration = generationsArray.getJSONArray(0);
        JSONObject firstGenObject = firstGeneration.getJSONObject(0);
        
        // Extract the "text" property
        String text = firstGenObject.getString("text");

		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	private StringBuilder getContentFromPages() {
		
		StringBuilder sb = new StringBuilder();
		try {
			for(String articleURL : articlePages) {
				Document doc;
				doc = Jsoup.connect(articleURL).get();
				Element article = doc.select("article").first();
				if (article != null) {
					Elements elements = article.select("p, div");
	                for (Element element : elements) {
	                    String text = element.text().trim();
	                    if (!text.isEmpty()) {
	                    	sb.append(text);
	                    }
	                }
				} else {
					LOGGER.info("No Article Tag present in Page.");
				}
			}
		} catch (Exception e) {
			LOGGER.error("Exception in getSummary",e);
		}
		return sb;
	}
	
	private String getFireFallAccessToken() { 		
		Map<String, String> headers = new HashMap<>();
		
        Map<String, String> params = new HashMap<>();
        params.put("client_id", CLIENT_ID);
        params.put("client_secret", CLIENT_SECRET);
        params.put("grant_type", GRANT_TYPE);
        params.put("code", CODE);
        String contentType = "application/x-www-form-urlencoded";
        String response = NativeHttpUtils.executePOST(headers, params, TOKEN_FIRE_FALL, contentType);
        if(isValidJson(response)) {
        	 JSONObject jsonObj = new JSONObject(response);
        	 accessToken = jsonObj.getString("access_token");
        }else {
        	LOGGER.error("Response from accesstoken call is not correct JSON : "+response);
        }
        
        return accessToken;       
	}

	public Long getNumberOfWords() {
		return numberOfWords;
	}

	public void setNumberOfWords(Long numberOfWords) {
		this.numberOfWords = numberOfWords;
	}

	public static boolean isValidJson(String response) {
        try {
            new JSONObject(response); // Try parsing as JSONObject
        } catch (JSONException ex) {
            try {
                new JSONArray(response); // Try parsing as JSONArray
            } catch (JSONException ex1) {
                return false; // If both fail, it's not valid JSON
            }
        }
        return true;
    }
}
