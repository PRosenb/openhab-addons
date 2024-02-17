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

import java.util.List;

import com.google.gson.annotations.SerializedName;

/**
 * Status response of IoTaWatt.
 *
 * @author Peter Rosenberg - Initial contribution
 */
public record StatusResponse(List<Inputs> inputs) {
    public record Inputs(int channel, @SerializedName("Vrms") Float vrms, @SerializedName("Hz") Float hz, Float phase,
            @SerializedName("Watts") Float watts) {
    }
}
