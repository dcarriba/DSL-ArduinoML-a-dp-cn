package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * A fixed PWM value (0-255), e.g. a dimmed LED.
 */
public class ConstantValue extends AnalogValue {

	private int value;

	public ConstantValue() { }

	public ConstantValue(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		this.value = value;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
