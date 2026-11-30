package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.LCD;

import java.util.ArrayList;
import java.util.List;

/**
 * Writes a message on one line of an LCD. The message is the ordered list of its parts.
 */
public class DisplayAction extends Action {

	private LCD lcd;
	private int line = 0;
	private List<MessagePart> parts = new ArrayList<MessagePart>();

	public LCD getLcd() {
		return lcd;
	}

	public void setLcd(LCD lcd) {
		this.lcd = lcd;
	}

	public int getLine() {
		return line;
	}

	public void setLine(int line) {
		this.line = line;
	}

	public List<MessagePart> getParts() {
		return parts;
	}

	public void setParts(List<MessagePart> parts) {
		this.parts = parts;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
