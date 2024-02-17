/**
 * Copyright (c) 2010-2024 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.iotawatt.internal;

import static org.openhab.binding.iotawatt.internal.IoTaWattBindingConstants.BINDING_ID;
import static org.openhab.binding.iotawatt.internal.IoTaWattConfiguration.REFRESH_INTERVAL_DEFAULT;

import java.net.URI;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.api.ContentResponse;
import org.eclipse.jetty.client.api.Request;
import org.openhab.binding.iotawatt.internal.model.IoTaWattChannelType;
import org.openhab.binding.iotawatt.internal.model.StatusResponse;
import org.openhab.core.library.types.QuantityType;
import org.openhab.core.thing.Channel;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.binding.BaseThingHandler;
import org.openhab.core.thing.binding.builder.ChannelBuilder;
import org.openhab.core.thing.binding.builder.ThingBuilder;
import org.openhab.core.thing.type.ChannelTypeUID;
import org.openhab.core.types.Command;
import org.openhab.core.types.UnDefType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

/**
 * The {@link IoTaWattHandler} is responsible for handling commands, which are
 * sent to one of the channels.
 *
 * @author Peter Rosenberg - Initial contribution
 */
@NonNullByDefault
public class IoTaWattHandler extends BaseThingHandler {
    private final Logger logger = LoggerFactory.getLogger(IoTaWattHandler.class);

    private final HttpClient httpClient;
    private final Gson gson = new Gson();
    private @Nullable IoTaWattConfiguration config;
    private @Nullable ScheduledFuture<?> fetchDataJob;

    public IoTaWattHandler(Thing thing, HttpClientProvider httpClientProvider) {
        super(thing);
        httpClient = httpClientProvider.getInsecureClient();
    }

    @Override
    public void handleCommand(ChannelUID channelUID, Command command) {
    }

    @Override
    public void initialize() {
        config = getConfigAs(IoTaWattConfiguration.class);

        // TODO: Initialize the handler.
        // The framework requires you to return from this method quickly, i.e. any network access must be done in
        // the background initialization below.
        // Also, before leaving this method a thing status from one of ONLINE, OFFLINE or UNKNOWN must be set. This
        // might already be the real thing status in case you can decide it directly.
        // In case you can not decide the thing status directly (e.g. for long running connection handshake using WAN
        // access or similar) you should set status UNKNOWN here and then decide the real status asynchronously in the
        // background.

        // set the thing status to UNKNOWN temporarily and let the background task decide for the real status.
        // the framework is then able to reuse the resources from the thing handler initialization.
        // we set this upfront to reliably check status updates in unit tests.
        updateStatus(ThingStatus.UNKNOWN);

        int refreshIntervalInSeconds = REFRESH_INTERVAL_DEFAULT;
        IoTaWattConfiguration localConfig = config;
        if (localConfig != null) {
            refreshIntervalInSeconds = localConfig.refreshIntervalInSeconds;
        }
        fetchDataJob = scheduler.scheduleAtFixedRate(this::pollDevice, 0, refreshIntervalInSeconds, TimeUnit.SECONDS);

        // These logging types should be primarily used by bindings
        // logger.trace("Example trace message");
        // logger.debug("Example debug message");
        // logger.warn("Example warn message");
        //
        // Logging to INFO should be avoided normally.
        // See https://www.openhab.org/docs/developer/guidelines.html#f-logging

        // Note: When initialization can NOT be done set the status with more details for further
        // analysis. See also class ThingStatusDetail for all available status details.
        // Add a description to give user information to understand why thing does not work as expected. E.g.
        // updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.CONFIGURATION_ERROR,
        // "Can not access device as username and/or password are invalid");
    }

    private void pollDevice() {
        final boolean thingReachable = fetchStatus();
        if (thingReachable) {
            updateStatus(ThingStatus.ONLINE);
        } else {
            updateStatus(ThingStatus.OFFLINE);
        }
    }

    @Override
    public void dispose() {
        ScheduledFuture<?> fetchDataJobLocal = this.fetchDataJob;
        if (fetchDataJobLocal != null) {
            fetchDataJobLocal.cancel(true);
            fetchDataJob = null;
        }
        super.dispose();
    }

    private boolean fetchStatus() {
        @Nullable
        IoTaWattConfiguration localConfig = this.config;
        if (localConfig == null) {
            return false;
        }
        try {
            @SuppressWarnings("HttpUrlsUsage")
            URI uri = URI.create("http://" + localConfig.hostname + "/status?state=&inputs=");
            final Request request = httpClient.newRequest(uri).method("GET");
            final ContentResponse response = request.send();
            final String content = response.getContentAsString();
            final StatusResponse statusResponse = gson.fromJson(content, StatusResponse.class);
            logger.info("statusResponse: {}", statusResponse);
            for (StatusResponse.Input input : statusResponse.inputs()) {
                final int channelNumber = input.channel();
                createAndUpdateInputChannel(channelNumber, input.watts(), IoTaWattChannelType.WATTS);
                createAndUpdateInputChannel(channelNumber, input.vrms(), IoTaWattChannelType.V_RMS);
                createAndUpdateInputChannel(channelNumber, input.hz(), IoTaWattChannelType.HZ);
            }
            return true;
        } catch (InterruptedException | TimeoutException | ExecutionException e) {
            logger.error("Error on getting data from IoTaWatt", e);
            return false;
        }
    }

    private void createAndUpdateInputChannel(int channelNumber, @Nullable Float value,
            IoTaWattChannelType ioTaWattChannelType) {
        final ChannelUID channelUID = getInputChannelUID(channelNumber, ioTaWattChannelType);
        if (value != null) {
            createInputChannelIfNotExists(channelUID, ioTaWattChannelType);
            updateState(channelUID, new QuantityType<>(value, ioTaWattChannelType.unit));
        } else {
            updateState(channelUID, UnDefType.NULL);
        }
    }

    private ChannelUID getInputChannelUID(int channelNumber, IoTaWattChannelType ioTaWattChannelType) {
        return new ChannelUID(getThing().getUID(), "input_" + channelNumber + "#" + ioTaWattChannelType.name);
    }

    private void createInputChannelIfNotExists(ChannelUID channelUID, IoTaWattChannelType ioTaWattChannelType) {
        final ChannelTypeUID channelTypeUID = new ChannelTypeUID(BINDING_ID, ioTaWattChannelType.name);
        if (getThing().getChannel(channelUID) == null) {
            ThingBuilder thingBuilder = editThing();
            Channel channel = ChannelBuilder.create(channelUID).withType(channelTypeUID).build();
            thingBuilder.withChannel(channel);
            updateThing(thingBuilder.build());
        }
    }
}
