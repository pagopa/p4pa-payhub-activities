package it.gov.pagopa.payhub.activities.config.rest;

import it.gov.pagopa.payhub.activities.config.json.JsonConfig;
import it.gov.pagopa.payhub.activities.exception.common.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.HttpClientErrorException;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

class HttpClientErrorJsonBodyHandlerTest {

  private final JsonMapper jsonMapper = new JsonConfig().objectMapperJackson3();

  HttpClientErrorJsonBodyHandlerTest() throws URISyntaxException {
  }

  private HttpClientErrorJsonBodyHandler<PuErrorDTO> buildHttpClientErrorHandler() {
    return new HttpClientErrorJsonBodyHandler<>(jsonMapper, "APPNAME",
      PuErrorDTO.class, e -> new PuErrorDTO(e.category(), e.code(), e.message(), e.fields()));
  }

  private final URI url = new URI("http://www.sample.com");
  private final MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, url);
  private final PuErrorDTO expectedPuErrorDTO = new PuErrorDTO("BAD_REQUEST", "BADREQUEST", "MESSAGE", List.of(new PuErrorDTO.ErrorFieldDTO("FIELD", "FIELDERRORCODE", "FIELDERRORMESSAGE")));
  private final byte[] expectedErrorBytes = jsonMapper.writeValueAsBytes(expectedPuErrorDTO);

  @ParameterizedTest
  @EnumSource(HttpStatus.class)
  void testHandledStatus(HttpStatus httpStatus) {
    boolean expected = httpStatus.is4xxClientError() && httpStatus != HttpStatus.TOO_MANY_REQUESTS;

    Assertions.assertEquals(expected, HttpClientErrorJsonBodyHandler.HANDLED_STATUS.test(httpStatus));
  }

  @Test
  void testNoBodyException() {
    // Given
    HttpClientErrorJsonBodyHandler<PuErrorDTO> httpClientHandler = buildHttpClientErrorHandler();
    try (MockClientHttpResponse response = new MockClientHttpResponse(new byte[0], HttpStatus.BAD_REQUEST)) {

      // When
      RestInvokeInvalidValueException result = Assertions.assertThrows(RestInvokeInvalidValueException.class, () -> httpClientHandler.handle(request, response));

      // Then
      Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getHttpStatus());
      Assertions.assertEquals("APPNAME", result.getApplicationName());
      Assertions.assertNull(result.getCategory());
      Assertions.assertEquals("APPNAME_BAD_REQUEST", result.getCode());
      Assertions.assertEquals("400 Bad Request", result.getMessage());
      Assertions.assertNull(result.getFields());
      Assertions.assertEquals("", result.getBody());
    }
  }


  @Test
  void testBodyException() {
    // Given
    HttpClientErrorJsonBodyHandler<PuErrorDTO> httpClientHandler = buildHttpClientErrorHandler();
    try (MockClientHttpResponse response = new MockClientHttpResponse(expectedErrorBytes, HttpStatus.BAD_REQUEST)) {

      // When
      RestInvokeInvalidValueException result = Assertions.assertThrows(RestInvokeInvalidValueException.class, () -> httpClientHandler.handle(request, response));

      // Then
      Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getHttpStatus());
      Assertions.assertEquals("APPNAME", result.getApplicationName());
      Assertions.assertEquals(expectedPuErrorDTO.category(), result.getCategory());
      Assertions.assertEquals(expectedPuErrorDTO.code(), result.getCode());
      Assertions.assertEquals(expectedPuErrorDTO.message(), result.getMessage());
      Assertions.assertEquals(expectedPuErrorDTO.fields(), result.getFields());
    }
  }

  @Test
  void testBodyExceptionWithCodeAndMessageFunctions() {
    // Given
    HttpClientErrorJsonBodyHandler<PuErrorDTO> httpClientHandler = new HttpClientErrorJsonBodyHandler<>(jsonMapper, "APPNAME",
      PuErrorDTO.class, PuErrorDTO::code, PuErrorDTO::message);
    try (MockClientHttpResponse response = new MockClientHttpResponse(expectedErrorBytes, HttpStatus.BAD_REQUEST)) {

      // When
      RestInvokeInvalidValueException result = Assertions.assertThrows(RestInvokeInvalidValueException.class, () -> httpClientHandler.handle(request, response));

      // Then
      Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getHttpStatus());
      Assertions.assertEquals("APPNAME", result.getApplicationName());
      Assertions.assertNull(result.getCategory());
      Assertions.assertEquals(expectedPuErrorDTO.code(), result.getCode());
      Assertions.assertEquals(expectedPuErrorDTO.message(), result.getMessage());
    }
  }

  @Test
  void testStatusOnly() {
    // Given
    HttpClientErrorJsonBodyHandler<Void> httpClientHandler = HttpClientErrorJsonBodyHandler.statusOnly("APPNAME");
    try (MockClientHttpResponse response = new MockClientHttpResponse("NOTJSON".getBytes(), HttpStatus.NOT_FOUND)) {

      // When
      RestInvokeNotFoundException result = Assertions.assertThrows(RestInvokeNotFoundException.class, () -> httpClientHandler.handle(request, response));

      // Then
      Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getHttpStatus());
      Assertions.assertEquals("APPNAME", result.getApplicationName());
      Assertions.assertEquals("APPNAME_NOT_FOUND", result.getCode());
      Assertions.assertEquals("404 Not Found", result.getMessage());
      Assertions.assertEquals("NOTJSON", result.getBody());
    }
  }

  @Test
  void testNoJsonBodyException() {
    // Given
    HttpClientErrorJsonBodyHandler<PuErrorDTO> httpClientHandler = buildHttpClientErrorHandler();
    try (MockClientHttpResponse response = new MockClientHttpResponse("INVALIDJSON".getBytes(), HttpStatus.BAD_REQUEST)) {

      // When
      HttpClientErrorException result = Assertions.assertThrows(HttpClientErrorException.class, () -> httpClientHandler.handle(request, response));

      // Then
      Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
      Assertions.assertEquals("INVALIDJSON", result.getResponseBodyAsString());
    }
  }

  private final Map<HttpStatus, Class<? extends BaseBusinessException>> httpStatus2ExpectedException = Map.of(
    HttpStatus.CONFLICT, RestInvokeConflictException.class,
    HttpStatus.FORBIDDEN, RestInvokeForbiddenException.class,
    HttpStatus.UNAUTHORIZED, RestInvokeNotAuthorizedException.class,
    HttpStatus.NOT_FOUND, RestInvokeNotFoundException.class
  );

  @Test
  void testBuildDefaultHttpClientExceptionTranscoder(){
    BiFunction<HttpClientErrorJsonBodyHandler.HttpErrorResponse, PuErrorDTO, RuntimeException> httpErrorTranscoder = HttpClientErrorJsonBodyHandler.buildDefaultHttpClientExceptionTranscoder("TEST", PuErrorDTO::code, PuErrorDTO::message);
    PuErrorDTO puErrorDTO = new PuErrorDTO("BAD_REQUEST", "BAD_REQUEST", "MESSAGE", null);

    for (HttpStatus httpStatus : HttpStatus.values()) {
      RuntimeException result = httpErrorTranscoder
        .apply(new HttpClientErrorJsonBodyHandler.HttpErrorResponse(httpStatus, httpStatus.getReasonPhrase(), ""), puErrorDTO);

      Assertions.assertInstanceOf(BaseBusinessException.class, result);
      Assertions.assertSame(puErrorDTO.code(), ((BaseBusinessException)result).getCode());
      Assertions.assertSame(puErrorDTO.message(), result.getMessage());

      Assertions.assertInstanceOf(RestInvokeException.class, result);
      RestInvokeException resultRestInvokeException = (RestInvokeException)result;
      Assertions.assertEquals("TEST", resultRestInvokeException.getApplicationName());
      Assertions.assertEquals(httpStatus, resultRestInvokeException.getHttpStatus());
      Assertions.assertNull(resultRestInvokeException.getCategory());

      Class<? extends BaseBusinessException> expectedException = httpStatus2ExpectedException.getOrDefault(httpStatus, InvalidValueException.class);
      Assertions.assertInstanceOf(expectedException, result);
    }
  }

  @Test
  void testBuildDefaultHttpClientExceptionTranscoder_noErrorCodeFunction(){
    BiFunction<HttpClientErrorJsonBodyHandler.HttpErrorResponse, PuErrorDTO, RuntimeException> httpErrorTranscoder = HttpClientErrorJsonBodyHandler.buildDefaultHttpClientExceptionTranscoder("TEST", null, PuErrorDTO::message);
    PuErrorDTO puErrorDTO = new PuErrorDTO("BAD_REQUEST", "BAD_REQUEST", "MESSAGE", null);

    for (HttpStatus httpStatus : HttpStatus.values()) {
      RuntimeException result = httpErrorTranscoder
        .apply(new HttpClientErrorJsonBodyHandler.HttpErrorResponse(httpStatus, httpStatus.getReasonPhrase(), ""), puErrorDTO);

      Assertions.assertInstanceOf(BaseBusinessException.class, result);
      Assertions.assertEquals(
        "TEST_" + httpStatus.name(),
        ((BaseBusinessException)result).getCode());
      Assertions.assertSame(puErrorDTO.message(), result.getMessage());

      Class<? extends BaseBusinessException> expectedException = httpStatus2ExpectedException.getOrDefault(httpStatus, InvalidValueException.class);
      Assertions.assertInstanceOf(expectedException, result);
    }
  }
}
