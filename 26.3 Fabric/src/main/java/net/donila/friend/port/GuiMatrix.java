package net.donila.friend.port;

import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;

public final class GuiMatrix {
    private GuiMatrix() {}

    public static Matrix4f toMatrix4f(Matrix3x2fc matrix) {
        return new Matrix4f(
            matrix.m00(), matrix.m01(), 0, 0,
            matrix.m10(), matrix.m11(), 0, 0,
            0, 0, 1, 0,
            matrix.m20(), matrix.m21(), 0, 1);
    }
}
