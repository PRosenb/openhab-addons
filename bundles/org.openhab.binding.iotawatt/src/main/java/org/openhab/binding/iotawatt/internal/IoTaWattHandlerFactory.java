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

import static org.openhab.binding.iotawatt.internal.IoTaWattBindingConstants.*;

import java.util.Set;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.binding.BaseThingHandlerFactory;
import org.openhab.core.thing.binding.ThingHandler;
import org.openhab.core.thing.binding.ThingHandlerFactory;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link IoTaWattHandlerFactory} is responsible for creating things and thing
 * handlers.
 *
 * @author Peter Rosenberg - Initial contribution
 */
@NonNullByDefault
@Component(configurationPid = "binding.iotawatt", service = ThingHandlerFactory.class)
public class IoTaWattHandlerFactory extends BaseThingHandlerFactory implements HttpClientProvider {
    private static final Set<ThingTypeUID> SUPPORTED_THING_TYPES_UIDS = Set.of(THING_TYPE_IOTAWATT);
    private final Logger logger = LoggerFactory.getLogger(IoTaWattHandlerFactory.class);

    private final HttpClient insecureClient;

    public IoTaWattHandlerFactory() {
        insecureClient = new HttpClient(new SslContextFactory.Client(true));
        // clear user agent, this needs to be set later in the thing configuration as additional header
        this.insecureClient.setUserAgentField(null);
        try {
            this.insecureClient.start();
        } catch (Exception e) {
            // catching exception is necessary due to the signature of HttpClient.start()
            logger.warn("Failed to start http client: {}", e.getMessage());
            throw new IllegalStateException("Could not create HttpClient", e);
        }
    }

    @Override
    public boolean supportsThingType(ThingTypeUID thingTypeUID) {
        return SUPPORTED_THING_TYPES_UIDS.contains(thingTypeUID);
    }

    @Override
    protected @Nullable ThingHandler createHandler(Thing thing) {
        ThingTypeUID thingTypeUID = thing.getThingTypeUID();

        if (THING_TYPE_IOTAWATT.equals(thingTypeUID)) {
            return new IoTaWattHandler(thing, this);
        }

        return null;
    }

    @Override
    public HttpClient getInsecureClient() {
        return insecureClient;
    }
}
