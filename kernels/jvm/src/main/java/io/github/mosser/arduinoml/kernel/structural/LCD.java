package io.github.mosser.arduinoml.kernel.structural;

import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * Text screen of the Electronic Bricks kit, driven with the LiquidCrystal library.
 */
public class LCD extends BusBrick {

	private int columns = 16;
	private int rows = 2;

	public int getColumns() {
		return columns;
	}

	public void setColumns(int columns) {
		this.columns = columns;
	}

	public int getRows() {
		return rows;
	}

	public void setRows(int rows) {
		this.rows = rows;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
}
