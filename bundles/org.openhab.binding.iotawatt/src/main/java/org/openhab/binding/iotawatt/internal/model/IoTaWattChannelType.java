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
package org.openhab.binding.iotawatt.internal.model;

import javax.measure.Unit;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.openhab.core.library.unit.Units;

/**
 * Enum for each channel type of IoTaWatt supported by this binding.
 *
 * @author Peter Rosenberg - Initial contribution
 */
@NonNullByDefault
public enum IoTaWattChannelType {
    WATTS("Number:Power", "watts", Units.WATT),
    V_RMS("Number:ElectricPotential", "vRms", Units.VOLT),
    HZ("Number:Frequency", "hz", Units.HERTZ);

    // TODO separate id for  definition
    public final String itemType;
    /**
     * Used as the type of the channel and as the last part of the channel UID.
     */
    public final String typeId;
    /**
     * Data type of the channel.
     */
    public final Unit<?> unit;

    IoTaWattChannelType(String itemType, String typeId, Unit<?> unit) {
        this.itemType = itemType;
        this.typeId = typeId;
        this.unit = unit;
    }
}
