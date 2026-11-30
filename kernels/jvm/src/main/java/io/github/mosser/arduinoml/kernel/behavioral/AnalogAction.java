package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.Actuator;

/**
 * Drives an actuator with PWM (analogWrite): its value is a constant or an analog sensor's reading.
 */
public class AnalogAction extends Action {

	private Actuator actuator;
	private AnalogValue value;

	public Actuator getActuator() {
		return actuator;
	}

	public void setActuator(Actuator actuator) {
		this.actuator = actuator;
	}

	public AnalogValue getValue() {
		return value;
	}

	public void setValue(AnalogValue value) {
		this.value = value;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
