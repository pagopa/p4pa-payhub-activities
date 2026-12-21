package it.gov.pagopa.payhub.activities.connector.printnotice;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.RestClient;

import java.util.Objects;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;

@ExtendWith(MockitoExtension.class)
class SignedUrlServiceImplTest {

    protected final RestClient.Builder restClientBuilder = Mockito.spy(RestClient.builder());
    protected final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).ignoreExpectOrder(true).build();
    private final ClientHttpRequestFactory mockRequestFactory = (ClientHttpRequestFactory) Objects.requireNonNull(ReflectionTestUtils.getField(restClientBuilder, "requestFactory"));

    @AfterEach
    void clear() {
        server.verify();
        server.reset();
        Mockito.reset(restClientBuilder);
    }

    private SignedUrlServiceImpl signedUrlService;

    private static final String SIGNED_URL = "http://url";

    @BeforeEach
    void setUp() {
        signedUrlService = new SignedUrlServiceImpl("APPNAME", restClientBuilder);

        // Restore clientRequestFactory to the mock one, as the SignedUrlServiceImpl constructor overrides it with a custom one.
        RestClient restClient = (RestClient) ReflectionTestUtils.getField(signedUrlService, "noRedirectRestClient");
        Assertions.assertNotNull(restClient);
        ReflectionTestUtils.setField(restClient, "clientRequestFactory", mockRequestFactory);
    }

    @Test
    void givenValidUrlAndAvailableFileWhenDownloadFileFromSignedUrlThenReturnFileContent() {
        byte[] expectedContent = "dummy-file-content".getBytes();
        server.expect(ExpectedCount.once(), requestTo(SIGNED_URL))
                .andRespond(MockRestResponseCreators.withSuccess(expectedContent, null));

        byte[] actualContent = signedUrlService.downloadFileFromSignedUrl(SIGNED_URL);

        Assertions.assertArrayEquals(expectedContent, actualContent);
    }

    @Test
    void givenEmptyResponseBodyWhenDownloadFileFromSignedUrlThenThrowsIllegalStateException() {
        server.expect(ExpectedCount.once(), requestTo(SIGNED_URL))
                .andRespond(MockRestResponseCreators.withSuccess());

       Assertions.assertThrows(IllegalStateException.class, () ->
                signedUrlService.downloadFileFromSignedUrl(SIGNED_URL)
       );
    }
}
