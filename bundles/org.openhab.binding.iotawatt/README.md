# IoTaWatt Binding

This binding integrates [IoTaWatt™ Open WiFi Electric Power Monitor](https://iotawatt.com/) into openHAB.

Limitations of this version:

- No authentication support
- Support of IoTaWatt's `Input` channels with the values below.

Supported values on the `Input` channels:

- Watts
- Voltage RMS
- AC Hertz

## Supported Things

IoTaWatt binding supports one Thing called `iotawatt`.

## Discovery

Auto-discovery is not yet implemented.

## Thing Configuration

### IoTaWatt Thing Configuration

| Name            | Type    | Description                           | Default | Required | Advanced |
|-----------------|---------|---------------------------------------|---------|----------|----------|
| hostname        | text    | Hostname or IP address of the device  | N/A     | yes      | no       |
| refreshInterval | integer | Interval the device is polled in sec. | 10      | no       | no       |

## Channels

| Channel | Type                     | Read/Write | Description              |
|---------|--------------------------|------------|--------------------------|
| Power   | Number:Power             | RO         | The current power        |
| Voltage | Number:ElectricPotential | RO         | The current voltage      |
| HZ      | Number:Frequency         | RO         | The current AC frequency |

## Full Example

_Provide a full usage example based on textual configuration files._
_*.things, *.items examples are mandatory as textual configuration is well used by many users._
_*.sitemap examples are optional._
