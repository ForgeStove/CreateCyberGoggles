package io.github.forgestove.create_cyber_goggles.content.schematic;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
class PoseAppliedVertexConsumer implements VertexConsumer {
	private final Matrix4f pose = new Matrix4f();
	private final Matrix3f normal = new Matrix3f();
	private final Vector3f scratch = new Vector3f();
	private VertexConsumer delegate;
	private float offX, offY, offZ;
	void prepare(VertexConsumer delegate, Matrix4f pose, Matrix3f normal, float offX, float offY, float offZ) {
		this.delegate = delegate;
		this.pose.set(pose);
		this.normal.set(normal);
		this.offX = offX;
		this.offY = offY;
		this.offZ = offZ;
	}
	@Override
	public @NotNull VertexConsumer vertex(double x, double y, double z) {
		pose.transformPosition((float) x + offX, (float) y + offY, (float) z + offZ, scratch);
		delegate.vertex(scratch.x(), scratch.y(), scratch.z());
		return this;
	}
	@Override
	public @NotNull VertexConsumer color(int red, int green, int blue, int alpha) {
		delegate.color(red, green, blue, alpha);
		return this;
	}
	@Override
	public @NotNull VertexConsumer uv(float u, float v) {
		delegate.uv(u, v);
		return this;
	}
	@Override
	public @NotNull VertexConsumer overlayCoords(int u, int v) {
		delegate.overlayCoords(u, v);
		return this;
	}
	@Override
	public @NotNull VertexConsumer uv2(int u, int v) {
		delegate.uv2(u, v);
		return this;
	}
	@Override
	public @NotNull VertexConsumer normal(float x, float y, float z) {
		normal.transform(x, y, z, scratch);
		delegate.normal(scratch.x(), scratch.y(), scratch.z());
		return this;
	}
	@Override
	public void endVertex() {
		delegate.endVertex();
	}
	@Override
	public void defaultColor(int red, int green, int blue, int alpha) {
		delegate.defaultColor(red, green, blue, alpha);
	}
	@Override
	public void unsetDefaultColor() {
		delegate.unsetDefaultColor();
	}
}
