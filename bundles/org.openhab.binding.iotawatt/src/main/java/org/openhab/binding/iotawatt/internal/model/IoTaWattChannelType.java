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

import org.openhab.core.library.unit.Units;

public enum IoTaWattChannelType {
    WATTS("watts", Units.WATT),
    V_RMS("vRms", Units.VOLT),
    HZ("hz", Units.HERTZ);

    public final String name;
    public final Unit<?> unit;

    IoTaWattChannelType(String name, Unit<?> unit) {
        this.name = name;
        this.unit = unit;
    }
}
