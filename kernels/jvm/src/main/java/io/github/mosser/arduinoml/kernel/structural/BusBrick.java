package io.github.mosser.arduinoml.kernel.structural;

import java.util.List;

/**
 * A brick plugged on a bus connector: it uses several pins of the board.
 */
public abstract class BusBrick extends Brick {

	private Bus bus;

	public Bus getBus() {
		return bus;
	}

	public void setBus(Bus bus) {
		this.bus = bus;
	}

	/** Derived: the pins made unavailable for other bricks (all the data pins of the bus). */
	public List<Integer> getUsedPins() {
		return bus.getPins();
	}

}
