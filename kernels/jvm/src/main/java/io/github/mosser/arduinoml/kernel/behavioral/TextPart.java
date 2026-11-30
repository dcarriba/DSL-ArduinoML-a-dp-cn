package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * Constant text of an LCD message, e.g. "button := ".
 */
public class TextPart extends MessagePart {

	private String text;

	public TextPart() { }

	public TextPart(String text) {
		this.text = text;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
