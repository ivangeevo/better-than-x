package ivangeevo.btx.api.achievement;

public record Pos(int x, int y) {
	public Pos offset(int dx, int dy) {
		return new Pos(this.x + dx, this.y + dy);
	}

	public Pos up(int n) {
		return offset(0, -n);
	}

	public Pos down(int n) {
		return offset(0, n);
	}
}