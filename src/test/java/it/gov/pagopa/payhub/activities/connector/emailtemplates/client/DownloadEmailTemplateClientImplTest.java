package it.gov.pagopa.payhub.activities.connector.emailtemplates.client;

import it.gov.pagopa.payhub.activities.enums.EmailTemplateName;
import it.gov.pagopa.payhub.activities.exception.RetryableActivityException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@ExtendWith(MockitoExtension.class)
class DownloadEmailTemplateClientImplTest {

    public static final String TEMPLATE_REPO_BASE_URL = "http://pagopa.local.it";
    private static final String BROKER_EXTERNAL_ID = "BROKER_EXTERNAL_ID";
    private static final EmailTemplateName EMAIL_TEMPLATE_NAME = EmailTemplateName.INGESTION_RECEIPT_OK;
    private static final String RELATIVE_FILE_PATH = "RELATIVE/FILE_PATH";
    public static final String URL = TEMPLATE_REPO_BASE_URL + "/" + BROKER_EXTERNAL_ID + "/" + EMAIL_TEMPLATE_NAME + "/" + RELATIVE_FILE_PATH;

    protected final RestClient.Builder restClientBuilder = Mockito.spy(RestClient.builder());
    protected final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).ignoreExpectOrder(true).build();
    private final ClientHttpRequestFactory mockRequestFactory = (ClientHttpRequestFactory) Objects.requireNonNull(ReflectionTestUtils.getField(restClientBuilder, "requestFactory"));

    @AfterEach
    void clear() {
        server.verify();
        server.reset();
        Mockito.reset(restClientBuilder);
    }

    private DownloadEmailTemplateClientImpl downloadTemplateFileClient;

    @BeforeEach
    void setUp() {
        downloadTemplateFileClient = new DownloadEmailTemplateClientImpl("APPNAME", TEMPLATE_REPO_BASE_URL, restClientBuilder);

        // Restore clientRequestFactory to the mock one, as the DownloadEmailTemplateClientImpl constructor overrides it with a custom one.
        RestClient restClient = (RestClient) ReflectionTestUtils.getField(downloadTemplateFileClient, "restClient");
        Assertions.assertNotNull(restClient);
        ReflectionTestUtils.setField(restClient, "clientRequestFactory", mockRequestFactory);
    }

    @Test
    void givenValidUrlAndAvailableFileWhenDownloadEmailTemplateFileThenReturnContent() {
        //GIVEN
        byte[] expectedContent = "dummy-file-content".getBytes(StandardCharsets.UTF_8);
        server.expect(ExpectedCount.once(), requestTo(URL))
                .andRespond(withSuccess(expectedContent, null));
        //WHEN
        Optional<byte[]> actualContent = downloadTemplateFileClient.downloadEmailTemplate(BROKER_EXTERNAL_ID, EMAIL_TEMPLATE_NAME, RELATIVE_FILE_PATH);
        //THEN
        Assertions.assertTrue(actualContent.isPresent());
        Assertions.assertArrayEquals(expectedContent, actualContent.get());
    }

    @Test
    void givenNotFoundWhenDownloadEmailTemplateThenReturnOptionalEmpty() {
        //GIVEN
        server.expect(ExpectedCount.once(), requestTo(URL))
                .andRespond(withResourceNotFound());

        //WHEN
        Optional<byte[]> actualContent = downloadTemplateFileClient.downloadEmailTemplate(BROKER_EXTERNAL_ID, EMAIL_TEMPLATE_NAME, RELATIVE_FILE_PATH);
        //THEN
        Assertions.assertTrue(actualContent.isEmpty());
    }

    @Test
    void givenExceptionWhenWhenDownloadEmailTemplateThenThrowsException() {
        //GIVEN
        server.expect(ExpectedCount.once(), requestTo(URL))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        //WHEN
        RetryableActivityException retryableActivityException =
                Assertions.assertThrows(RetryableActivityException.class, () -> downloadTemplateFileClient.downloadEmailTemplate(BROKER_EXTERNAL_ID, EMAIL_TEMPLATE_NAME, RELATIVE_FILE_PATH));
        //THEN
        Assertions.assertEquals("Error in GET call to URI \"%s\"".formatted(URL), retryableActivityException.getMessage());
        Assertions.assertNotNull(retryableActivityException.getCause());
        Assertions.assertEquals("500 Internal Server Error: [no body]", retryableActivityException.getCause().getMessage());
    }

    @Test
    void givenNullRelativeFilePathWhenDownloadEmailTemplateThenReturnOptionalEmpty() {
        //GIVEN
        String relativeFilePath = null;
        //WHEN
        Optional<byte[]> actualContent = downloadTemplateFileClient.downloadEmailTemplate(BROKER_EXTERNAL_ID, EMAIL_TEMPLATE_NAME, relativeFilePath);
        //THEN
        Assertions.assertTrue(actualContent.isEmpty());
    }
}