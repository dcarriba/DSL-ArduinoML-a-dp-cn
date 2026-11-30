package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitable;
import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * Something a state does on entry: DigitalAction (digitalWrite), and later AnalogAction and DisplayAction.
 */
public abstract class Action implements Visitable {

	@Override
	public abstract void accept(Visitor visitor);
}
