package com.adobe.kbank.core.services.Impl;

import com.adobe.kbank.core.services.ArticleConfig;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@Component(service= {ArticleConfig.class})
@Designate(ocd=ArticlesConfigImpl.Config.class)
public class ArticlesConfigImpl implements ArticleConfig {

    String clientID;
    String clientSecret;
    String fireFallURL;
    String accessToken;

    @Override
    public String getClientID() {
        return clientID;
    }

    @Override
    public String getClientSecret() {
        return clientSecret;
    }

    @Override
    public String getFireFallURL() {
        return fireFallURL;
    }

    @Override
    public String getAccessToken() {
        return accessToken;
    }

    @ObjectClassDefinition(name="KBank Configurations")
    @interface Config{

        @AttributeDefinition(name="CLIENT_ID", description = "")
        String clientID() default "sv-ai-poc";

        @AttributeDefinition(name="CLIENT_SECRET", description = "")
        String clientSecret() default "s8e-SbPf9N115qXWfjFLDjSMpnJZT9UMKawK";

        @AttributeDefinition(name="Firefall URL", description = "")
        String fireFallURL() default "https://ims-na1-stg1.adobelogin.com/ims/token/v2";

        @AttributeDefinition(name="Access Token", description = "")
        String accessToken() default "eyJhbGciOiJSUzI1NiIsIng1dSI6Imltc19uYTEtc3RnMS1rZXktcGFjLTEuY2VyIiwia2lkIjoiaW1zX25hMS1zdGcxLWtleS1wYWMtMSIsIml0dCI6InBhYyJ9.eyJpZCI6InN2LWFpLXBvY19zdGciLCJ0eXBlIjoiYXV0aG9yaXphdGlvbl9jb2RlIiwiY2xpZW50X2lkIjoic3YtYWktcG9jIiwidXNlcl9pZCI6InN2LWFpLXBvY0BBZG9iZUlEIiwiYXMiOiJpbXMtbmExLXN0ZzEiLCJvdG8iOmZhbHNlLCJzY29wZSI6InN5c3RlbSIsImNyZWF0ZWRfYXQiOiIxNjg5MzM0NjkwNzUwIn0.I2iTqcbPfxcoxYLzeJNjtV6_zdhJL44jYEsM13LpRaKXJcXZn7oiz24I8bgvqYIu06jOMtkDrFKnAHRf8kYOnYLDz8w_WnbrnNCg3Imx5-cKtCY15toykT1ldD5iX2kdGqw4jMn2cUSiHeRLu2SibGQKGA6m1utkwf4GEDF-I02Xd42JEZcy7jV5-zaunHp00ClObJHwJ_dJXFS66LE3a3XQSdEYCigB_PTeMsOMHmukunqh5BHhfhYWXFHX0dmZYp07_ZVNABSc5TntcTUax3_a_Mcncez1dHkdqSCzzOtyHmqec00Utj5kX-GFvzm1pD9_L1u55wRgoKgGArekOw";

    }

    @Activate
    protected void activate(Config config){
        this.clientID = config.clientID();
        this.clientSecret = config.clientSecret();
        this.fireFallURL = config.fireFallURL();
        this.accessToken = config.accessToken();
    }

}



