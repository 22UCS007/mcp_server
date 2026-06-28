package com.example.buildmonitor;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Runtime configuration read from application.yml / environment variables.
 */
@ConfigurationProperties(prefix = "build-portal")
public class BuildPortalProperties {

    private String baseUrl;
    private String jenkinsUser = "";
    private String jenkinsToken = "";
    private boolean verifySsl = false;

    public String getBaseUrl() {
        return baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$", "");
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getJenkinsUser() {
        return jenkinsUser == null ? "" : jenkinsUser.trim();
    }

    public void setJenkinsUser(String jenkinsUser) {
        this.jenkinsUser = jenkinsUser;
    }

    public String getJenkinsToken() {
        return jenkinsToken == null ? "" : jenkinsToken.trim();
    }

    public void setJenkinsToken(String jenkinsToken) {
        this.jenkinsToken = jenkinsToken;
    }

    public boolean isVerifySsl() {
        return verifySsl;
    }

    public void setVerifySsl(boolean verifySsl) {
        this.verifySsl = verifySsl;
    }
}
