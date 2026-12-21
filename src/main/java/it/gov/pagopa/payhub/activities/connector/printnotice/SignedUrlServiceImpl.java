package it.gov.pagopa.payhub.activities.connector.printnotice;

import it.gov.pagopa.payhub.activities.performancelogger.RestInvokePerformanceLogger;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Lazy
@Service
public class SignedUrlServiceImpl implements SignedUrlService {
    private final RestClient noRedirectRestClient;

    public SignedUrlServiceImpl(
            @Value("${spring.application.name}") String applicationName,
            RestClient.Builder restClientBuilder
    ) {
        CloseableHttpClient httpClient = HttpClients.custom()
                .disableRedirectHandling()
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);

        this.noRedirectRestClient = restClientBuilder
                .requestFactory(factory)
                .requestInterceptors(interceptors -> interceptors.add(new RestInvokePerformanceLogger(applicationName)))
                .build();
    }

    @Override
    public byte[] downloadFileFromSignedUrl(String signedUrl) {
        URI uri = URI.create(signedUrl);

        byte[] response = noRedirectRestClient.get().uri(uri).retrieve().body(byte[].class);
        if (response == null) {
            throw new IllegalStateException(String.format("[INVALID_FILE_EMPTY] Downloaded file from signed url: %s", signedUrl));
        }

        return response;
    }
}
