package ivangeevo.btx.impl.achievement;

public record SceneFrame(int left, int top, int width, int height, double zoom, double shiftX, double shiftY) {
	public double tileSize() {
		return 16.0 * this.zoom;
	}

	public double originX() {
		return this.left + this.width / 2.0 - this.zoom * this.shiftX;
	}

	public double originY() {
		return this.top + this.height / 2.0 - this.zoom * this.shiftY;
	}

	public double screenX(double worldPx) {
		return this.left + this.width / 2.0 + (worldPx - this.shiftX) * this.zoom;
	}

	public double screenY(double worldPx) {
		return this.top + this.height / 2.0 + (worldPx - this.shiftY) * this.zoom;
	}

	public double tileX(int mouseX) {
		return ((mouseX - this.left - this.width / 2.0) / this.zoom + this.shiftX) / 16.0;
	}

	public double tileY(int mouseY) {
		return ((mouseY - this.top - this.height / 2.0) / this.zoom + this.shiftY) / 16.0;
	}

	public boolean contains(int screenX, int screenY) {
		return screenX >= this.left && screenY >= this.top && screenX < this.left + this.width && screenY < this.top + this.height;
	}
}