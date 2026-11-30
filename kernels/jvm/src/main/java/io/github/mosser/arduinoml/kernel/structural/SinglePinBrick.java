package io.github.mosser.arduinoml.kernel.structural;

/**
 * A brick wired to a single pin of the board (digital or analog).
 */
public abstract class SinglePinBrick extends Brick {

	private int pin;

	public int getPin() {
		return pin;
	}

	public void setPin(int pin) {
		this.pin = pin;
	}

}
