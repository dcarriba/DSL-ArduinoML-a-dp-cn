package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.AnalogSensor;

/**
 * The current reading of an analog sensor, transferred to an actuator.
 * Uses the raw reading (0-1023) mapped to 0-255, not the converted value (scale / offset).
 */
public class SensorValue extends AnalogValue {

	private AnalogSensor sensor;

	public SensorValue() { }

	public SensorValue(AnalogSensor sensor) {
		this.sensor = sensor;
	}

	public AnalogSensor getSensor() {
		return sensor;
	}

	public void setSensor(AnalogSensor sensor) {
		this.sensor = sensor;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
