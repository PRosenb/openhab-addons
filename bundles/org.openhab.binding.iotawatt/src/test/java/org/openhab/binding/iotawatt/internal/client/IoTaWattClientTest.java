package org.openhab.binding.iotawatt.internal.client;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.api.ContentResponse;
import org.eclipse.jetty.client.api.Request;
import org.eclipse.jetty.http.HttpMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openhab.binding.iotawatt.internal.model.StatusResponse;

import com.google.gson.Gson;

@ExtendWith(MockitoExtension.class)
class IoTaWattClientTest {
    @Mock
    private HttpClient httpClient;
    @Mock
    private Gson gson;

    private IoTaWattClient client;

    @Test
    void fetchStatus_whenSuccess_returnObject()
            throws URISyntaxException, ExecutionException, InterruptedException, TimeoutException {
        // given
        client = new IoTaWattClient(httpClient, "hostname", gson);
        Request request = mock(Request.class);
        when(httpClient.newRequest(any(URI.class))).thenReturn(request);
        when(request.method(any(HttpMethod.class))).thenReturn(request);
        ContentResponse contentResponse = mock(ContentResponse.class);
        when(request.send()).thenReturn(contentResponse);
        when(contentResponse.getContentAsString()).thenReturn("response content");
        StatusResponse statusResponse = mock(StatusResponse.class);
        Class<StatusResponse> statusResponseClass = StatusResponse.class;
        when(gson.fromJson(anyString(), eq(statusResponseClass))).thenReturn(statusResponse);

        // when
        StatusResponse statusResponseResult = client.fetchStatus();

        // then
        assertThat(statusResponseResult, is(statusResponse));
    }

    @Test
    void fetchStatus_whenWrongHost_throwException() {
        // given
        client = new IoTaWattClient(httpClient, " ", gson);

        // when
        assertThrows(URISyntaxException.class, () -> client.fetchStatus());
    }
}
