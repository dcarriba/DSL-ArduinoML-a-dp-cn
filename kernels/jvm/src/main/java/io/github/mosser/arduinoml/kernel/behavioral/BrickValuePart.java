package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick;

/**
 * The current value of a sensor or actuator in an LCD message:
 * ON / OFF for digital values, a number for analog ones.
 */
public class BrickValuePart extends MessagePart {

	private SinglePinBrick brick;

	public BrickValuePart() { }

	public BrickValuePart(SinglePinBrick brick) {
		this.brick = brick;
	}

	public SinglePinBrick getBrick() {
		return brick;
	}

	public void setBrick(SinglePinBrick brick) {
		this.brick = brick;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
