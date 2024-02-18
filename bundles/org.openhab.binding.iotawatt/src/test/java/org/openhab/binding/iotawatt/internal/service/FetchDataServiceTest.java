package org.openhab.binding.iotawatt.internal.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openhab.binding.iotawatt.internal.client.IoTaWattClient;
import org.openhab.binding.iotawatt.internal.model.StatusResponse;
import org.openhab.core.thing.ThingStatus;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FetchDataServiceTest {
    @Mock
    private DeviceHandlerCallback deviceHandlerCallback;
    @Mock
    private IoTaWattClient ioTaWattClient;
    @InjectMocks
    private FetchDataService fetchDataService;
    @Mock
    private StatusResponse statusResponse;

    @BeforeEach
    private void init() {
        fetchDataService.setIoTaWattClient(ioTaWattClient);
    }

    @Test
    void pollDevice_whenSuccessResponse_updateStatusToOnline() throws ExecutionException, InterruptedException, TimeoutException {
        // given
        when(ioTaWattClient.fetchStatus()).thenReturn(statusResponse);

        // when
        fetchDataService.pollDevice();

        // then
        verify(deviceHandlerCallback).updateStatus(ThingStatus.ONLINE);
    }
}
