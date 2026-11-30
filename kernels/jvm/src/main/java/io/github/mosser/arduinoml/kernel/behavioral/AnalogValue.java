package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitable;
import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * The number (0-255) given to an actuator by an AnalogAction: a constant or a value read from an analog sensor.
 */
public abstract class AnalogValue implements Visitable {

	@Override
	public abstract void accept(Visitor visitor);
}
