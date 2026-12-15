package ivangeevo.btx.api.achievement;

/** Per-frame changes to an object, reset every frame before behaviors run. dx and dy are in tiles. */
public final class Transform {
	public float dx;
	public float dy;
	public float pitch;
	public float yaw;
	public float roll;
	public float scale;
	/** Which sprite frame to show; wraps around. */
	public int frame;
	public boolean visible;

	public Transform() {
		reset();
	}

	public void reset() {
		this.dx = 0.0F;
		this.dy = 0.0F;
		this.pitch = 0.0F;
		this.yaw = 0.0F;
		this.roll = 0.0F;
		this.scale = 1.0F;
		this.frame = 0;
		this.visible = true;
	}
}