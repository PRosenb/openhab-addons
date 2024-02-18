package org.openhab.binding.iotawatt.internal.service;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.ThingUID;
import org.openhab.core.thing.type.ChannelTypeUID;
import org.openhab.core.types.State;

@NonNullByDefault
public interface DeviceHandlerCallback {
    void updateStatus(ThingStatus status);

    void updateStatus(ThingStatus status, ThingStatusDetail statusDetail);

    void updateState(ChannelUID channelUID, State state);

    ThingUID getThingUID();

    void addChannelIfNotExists(ChannelUID channelUID, ChannelTypeUID channelTypeUID);
}
