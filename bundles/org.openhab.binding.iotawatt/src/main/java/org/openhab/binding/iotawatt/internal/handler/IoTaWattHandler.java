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
package org.openhab.binding.iotawatt.internal.handler;

import static org.openhab.binding.iotawatt.internal.IoTaWattBindingConstants.BINDING_ID;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.iotawatt.internal.IoTaWattClientProvider;
import org.openhab.binding.iotawatt.internal.IoTaWattConfiguration;
import org.openhab.binding.iotawatt.internal.client.IoTaWattClient;
import org.openhab.binding.iotawatt.internal.model.IoTaWattChannelType;
import org.openhab.binding.iotawatt.internal.model.StatusResponse;
import org.openhab.core.library.types.QuantityType;
import org.openhab.core.thing.Channel;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.binding.BaseThingHandler;
import org.openhab.core.thing.binding.builder.ChannelBuilder;
import org.openhab.core.thing.binding.builder.ThingBuilder;
import org.openhab.core.thing.type.ChannelTypeUID;
import org.openhab.core.types.Command;
import org.openhab.core.types.UnDefType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link IoTaWattHandler} is responsible for handling commands, which are
 * sent to one of the channels.
 *
 * @author Peter Rosenberg - Initial contribution
 */
@NonNullByDefault
public class IoTaWattHandler extends BaseThingHandler {
    public static final String INPUT_CHANNEL_PREFIX = "input_";
    private final Logger logger = LoggerFactory.getLogger(IoTaWattHandler.class);

    private final IoTaWattClientProvider ioTaWattClientProvider;
    private @Nullable ScheduledFuture<?> fetchDataJob;
    private @Nullable IoTaWattClient ioTaWattClient;

    public IoTaWattHandler(Thing thing, IoTaWattClientProvider ioTaWattClientProvider) {
        super(thing);
        this.ioTaWattClientProvider = ioTaWattClientProvider;
    }

    @Override
    public void handleCommand(ChannelUID channelUID, Command command) {
    }

    @Override
    public void initialize() {
        final IoTaWattConfiguration config = getConfigAs(IoTaWattConfiguration.class);
        ioTaWattClient = ioTaWattClientProvider.getIoTaWattClient(config.hostname);

        updateStatus(ThingStatus.UNKNOWN);

        final int refreshIntervalInSeconds = config.refreshIntervalInSeconds;
        fetchDataJob = scheduler.scheduleAtFixedRate(this::pollDevice, 0, refreshIntervalInSeconds, TimeUnit.SECONDS);

        // TODO These logging types should be primarily used by bindings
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

    @Override
    public void dispose() {
        ScheduledFuture<?> fetchDataJobLocal = this.fetchDataJob;
        if (fetchDataJobLocal != null) {
            fetchDataJobLocal.cancel(true);
            fetchDataJob = null;
        }
        super.dispose();
    }

    private void pollDevice() {
        @Nullable
        IoTaWattClient ioTaWattClientLocal = this.ioTaWattClient;
        if (ioTaWattClientLocal == null) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.HANDLER_INITIALIZING_ERROR);
            return;
        }

        try {
            final StatusResponse statusResponse = ioTaWattClientLocal.fetchStatus();
            updateStatus(ThingStatus.ONLINE);

            updateChannels(statusResponse);
        } catch (InterruptedException e) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.NOT_YET_READY);
        } catch (TimeoutException e) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.COMMUNICATION_ERROR);
        } catch (ExecutionException e) {
            logger.error("Error on getting data from IoTaWatt", e);
            updateStatus(ThingStatus.OFFLINE);
        }
    }

    private void updateChannels(StatusResponse statusResponse) {
        for (final StatusResponse.Input input : statusResponse.inputs()) {
            final int channelNumber = input.channel();
            createAndUpdateInputChannel(channelNumber, input.watts(), IoTaWattChannelType.WATTS);
            createAndUpdateInputChannel(channelNumber, input.vrms(), IoTaWattChannelType.V_RMS);
            createAndUpdateInputChannel(channelNumber, input.hz(), IoTaWattChannelType.HZ);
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
        return new ChannelUID(getThing().getUID(),
                INPUT_CHANNEL_PREFIX + channelNumber + "#" + ioTaWattChannelType.name);
    }

    private void createInputChannelIfNotExists(ChannelUID channelUID, IoTaWattChannelType ioTaWattChannelType) {
        final ChannelTypeUID channelTypeUID = new ChannelTypeUID(BINDING_ID, ioTaWattChannelType.name);
        if (getThing().getChannel(channelUID) == null) {
            ThingBuilder thingBuilder = editThing();
            final Channel channel = ChannelBuilder.create(channelUID).withType(channelTypeUID).build();
            thingBuilder.withChannel(channel);
            updateThing(thingBuilder.build());
        }
    }
}
