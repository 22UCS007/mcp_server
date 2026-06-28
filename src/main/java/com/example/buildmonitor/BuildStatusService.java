package com.example.buildmonitor;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.http.HttpClient;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The single tool's logic: fetch build status from the Build Portal's status-check.
 */
@Service
public class BuildStatusService {

    private final BuildPortalProperties props;
    private final RestClient restClient;

    public BuildStatusService(BuildPortalProperties props) {
        this.props = props;
        this.restClient = buildClient(props);
    }

    @Tool(name = "get_build_status",
          description = "Get latest build status and versions for a product's jobs on a branch. "
                  + "Fetches from the Build Portal (POST /build/api/status-check). Returns a map "
                  + "with a 'results' list; each job has: job_name, group, status, built_version, "
                  + "parent_version, bom_version, bom_status, build_number, build_url.")
    public Map<String, Object> getBuildStatus(
            @ToolParam(description = "Product name, e.g. \"nwp\".") String product,
            @ToolParam(description = "Branch name, e.g. \"develop\".") String branch,
            @ToolParam(required = false,
                       description = "Optional list of job names to limit to; omit for all jobs.")
            List<String> jobNames) {

        String url = props.getBaseUrl() + "/build/api/status-check";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("product", product);
        body.put("branch", branch);
        body.put("username", props.getJenkinsUser());
        body.put("password", props.getJenkinsToken());
        body.put("selected_jobs", jobNames != null ? jobNames : List.of());

        try {
            Map<String, Object> data = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("product", product);
            result.put("branch", branch);
            result.put("source", "build-portal");
            if (data != null) {
                result.putAll(data);
            }
            return result;
        } catch (Exception ex) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("product", product);
            error.put("branch", branch);
            error.put("source", "build-portal");
            error.put("error", ex.getMessage());
            error.put("results", List.of());
            error.put("checked_at", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            return error;
        }
    }

    /**
     * verifySsl=false builds a trust-all client, matching a verify=false setting.
     * Only relevant if the base URL uses https.
     */
    private static RestClient buildClient(BuildPortalProperties props) {
        if (props.isVerifySsl()) {
            return RestClient.create();
        }
        try {
            TrustManager[] trustAll = {new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] chain, String authType) { }
                public void checkServerTrusted(X509Certificate[] chain, String authType) { }
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
            }};
            SSLContext ssl = SSLContext.getInstance("TLS");
            ssl.init(null, trustAll, new SecureRandom());
            HttpClient jdk = HttpClient.newBuilder().sslContext(ssl).build();
            return RestClient.builder()
                    .requestFactory(new JdkClientHttpRequestFactory(jdk))
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to build trust-all RestClient", e);
        }
    }
}
