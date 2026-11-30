package io.github.mosser.arduinoml.kernel.structural;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Bus connectors of the board. Each lists the Uno pins of its connector pins 2 to 9
 * (pin 1 is VCC, pin 10 is GND). A0..A5 = 14..19.
 */
public enum Bus {
	BUS1(2, 3, 4, 5, 6, 7, 8, 9),           // D2 D3 D4 D5 D6 D7 D8 D9
	BUS2(10, 11, 12, 13, 14, 15, 16, 17),   // D10 D11 D12 D13 A0 A1 A2 A3
	BUS3(10, 11, 12, 13, 18, 19, 1, 0);     // D10 D11 D12 D13 A4 A5 D1 D0

	private final List<Integer> pins;

	Bus(Integer... pins) {
		this.pins = Collections.unmodifiableList(Arrays.asList(pins));
	}

	/** All 8 data pins of the connector: none of them can be used by another brick. */
	public List<Integer> getPins() {
		return pins;
	}

	/** Connector pins 2 to 8, in order: the pins given to the LiquidCrystal constructor. */
	public List<Integer> getLcdPins() {
		return pins.subList(0, 7);
	}
}
