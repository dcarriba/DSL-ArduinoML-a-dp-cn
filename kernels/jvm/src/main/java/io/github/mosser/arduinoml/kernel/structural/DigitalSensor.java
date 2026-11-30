package io.github.mosser.arduinoml.kernel.structural;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * A sensor read as HIGH / LOW (e.g. a button).
 */
public class DigitalSensor extends Sensor {

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
