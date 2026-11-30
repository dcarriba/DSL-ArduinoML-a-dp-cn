package io.github.mosser.arduinoml.kernel.structural;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * A sensor read through the ADC (analogRead, pins A0-A5 = 14-19), e.g. a temperature sensor.
 * Its physical value is: analogRead(pin) * scale + offset.
 */
public class AnalogSensor extends Sensor {

	private double scale = 1.0;
	private double offset = 0.0;

	public double getScale() {
		return scale;
	}

	public void setScale(double scale) {
		this.scale = scale;
	}

	public double getOffset() {
		return offset;
	}

	public void setOffset(double offset) {
		this.offset = offset;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
