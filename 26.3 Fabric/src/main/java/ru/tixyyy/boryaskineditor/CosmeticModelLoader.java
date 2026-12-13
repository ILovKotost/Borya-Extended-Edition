/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.rendertype.RenderType
 *  net.minecraft.resources.Identifier
 *  net.minecraft.client.Minecraft
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack.Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.donila.friend.client.GeometryBuffers
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  com.mojang.math.Axis
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package ru.tixyyy.boryaskineditor;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import ru.tixyyy.boryaskineditor.CosmeticModelManager;

public final class CosmeticModelLoader {
    private static final net.minecraft.resources.Identifier WHITE_FALLBACK = net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"minecraft", (String)"textures/misc/white.png");
    private static final Map<String, ParsedModel> CACHE = new HashMap<String, ParsedModel>();
    private static final Set<net.minecraft.resources.Identifier> OWNED_TEXTURES = new HashSet<net.minecraft.resources.Identifier>();
    private static final Set<String> FAILED = new HashSet<String>();
    private static int texCounter = 0;

    private CosmeticModelLoader() {
    }

    public static ParsedModel getModel(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        ParsedModel cached = CACHE.get(fileName);
        if (cached != null) {
            return cached;
        }
        if (FAILED.contains(fileName)) {
            return null;
        }
        Path path = CosmeticModelManager.FOLDER.resolve(fileName);
        boolean builtin = CosmeticModelManager.BUILTINS.containsKey(fileName);
        if (!builtin && !Files.isRegularFile(path, new LinkOption[0])) {
            return null;
        }
        HashSet<net.minecraft.resources.Identifier> texturesBefore = new HashSet<net.minecraft.resources.Identifier>(OWNED_TEXTURES);
        try {
            ParsedModel parsed;
            String lower = fileName.toLowerCase(Locale.ROOT);
            ParsedModel parsedModel = parsed = lower.endsWith(".glb") ? CosmeticModelLoader.loadGlb(fileName, path) : CosmeticModelLoader.loadJsonModel(fileName, path, builtin);
            if (parsed != null) {
                CACHE.put(fileName, parsed);
                return parsed;
            }
        }
        catch (Exception e) {
            System.err.println("[BoryaSkinEditor] \u041e\u0448\u0438\u0431\u043a\u0430 \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0438 \u043c\u043e\u0434\u0435\u043b\u0438: " + fileName);
            e.printStackTrace();
        }
        CosmeticModelLoader.freeTexturesAddedSince(texturesBefore);
        FAILED.add(fileName);
        return null;
    }

    private static void freeTexturesAddedSince(Set<net.minecraft.resources.Identifier> before) {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        Iterator<net.minecraft.resources.Identifier> iterator = OWNED_TEXTURES.iterator();
        while (iterator.hasNext()) {
            net.minecraft.resources.Identifier id = iterator.next();
            if (before.contains(id)) continue;
            if (client != null) {
                client.getTextureManager().release(id);
            }
            iterator.remove();
        }
    }

    private static ParsedModel loadJsonModel(String fileName, Path path, boolean builtin) throws Exception {
        String raw;
        if (builtin) {
            try (var in = CosmeticModelLoader.class.getResourceAsStream("/assets/mcfriend/cosmetics/" + fileName)) {
                if (in == null) throw new java.io.IOException("Missing model " + fileName);
                raw = new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
            }
        } else {
            raw = Files.readString(path);
        }
        JsonObject root = JsonParser.parseString((String)raw).getAsJsonObject();
        int texW = 64;
        int texH = 64;
        if (root.has("resolution") && root.get("resolution").isJsonObject()) {
            JsonObject res = root.getAsJsonObject("resolution");
            texW = res.has("width") ? res.get("width").getAsInt() : 64;
            texH = res.has("height") ? res.get("height").getAsInt() : 64;
        } else if (root.has("texture_size") && root.get("texture_size").isJsonArray()) {
            JsonArray arr = root.getAsJsonArray("texture_size");
            texW = arr.get(0).getAsInt();
            texH = arr.get(1).getAsInt();
        }
        texW = Math.max(1, texW);
        texH = Math.max(1, texH);
        net.minecraft.resources.Identifier textureId = CosmeticModelLoader.loadTexture(fileName, path, root);
        ArrayList<CubeElement> cubes = new ArrayList<CubeElement>();
        if (root.has("elements") && root.get("elements").isJsonArray()) {
            for (JsonElement el : root.getAsJsonArray("elements")) {
                JsonArray orig;
                JsonObject obj;
                if (!el.isJsonObject() || !(obj = el.getAsJsonObject()).has("from") || !obj.has("to")) continue;
                JsonArray from = obj.getAsJsonArray("from");
                JsonArray to = obj.getAsJsonArray("to");
                if (from.size() < 3 || to.size() < 3) continue;
                float fx = from.get(0).getAsFloat();
                float fy = from.get(1).getAsFloat();
                float fz = from.get(2).getAsFloat();
                float tx = to.get(0).getAsFloat();
                float ty = to.get(1).getAsFloat();
                float tz = to.get(2).getAsFloat();
                float ox = (fx + tx) * 0.5f;
                float oy = (fy + ty) * 0.5f;
                float oz = (fz + tz) * 0.5f;
                float rx = 0.0f;
                float ry = 0.0f;
                float rz = 0.0f;
                if (obj.has("origin") && obj.get("origin").isJsonArray() && (orig = obj.getAsJsonArray("origin")).size() >= 3) {
                    ox = orig.get(0).getAsFloat();
                    oy = orig.get(1).getAsFloat();
                    oz = orig.get(2).getAsFloat();
                }
                if (obj.has("rotation")) {
                    JsonElement rotEl = obj.get("rotation");
                    if (rotEl.isJsonArray()) {
                        JsonArray rArr = rotEl.getAsJsonArray();
                        if (rArr.size() >= 3) {
                            rx = rArr.get(0).getAsFloat();
                            ry = rArr.get(1).getAsFloat();
                            rz = rArr.get(2).getAsFloat();
                        }
                    } else if (rotEl.isJsonObject()) {
                        JsonArray orig2;
                        JsonObject rObj = rotEl.getAsJsonObject();
                        if (rObj.has("origin") && (orig2 = rObj.getAsJsonArray("origin")).size() >= 3) {
                            ox = orig2.get(0).getAsFloat();
                            oy = orig2.get(1).getAsFloat();
                            oz = orig2.get(2).getAsFloat();
                        }
                        String axis = rObj.has("axis") ? rObj.get("axis").getAsString() : "y";
                        float angle = rObj.has("angle") ? rObj.get("angle").getAsFloat() : 0.0f;
                        switch (axis) {
                            case "x": {
                                rx = angle;
                                break;
                            }
                            case "y": {
                                ry = angle;
                                break;
                            }
                            case "z": {
                                rz = angle;
                            }
                        }
                    }
                }
                Map<String, FaceUV> faces = CosmeticModelLoader.parseFaces(obj, texW, texH);
                cubes.add(new CubeElement(fx, fy, fz, tx, ty, tz, ox, oy, oz, rx, ry, rz, faces));
            }
        }
        return new ParsedModel(fileName, textureId, texW, texH, cubes, new ArrayList<MeshPrimitive>());
    }

    private static Map<String, FaceUV> parseFaces(JsonObject cubeObj, int texW, int texH) {
        HashMap<String, FaceUV> map = new HashMap<String, FaceUV>();
        if (!cubeObj.has("faces") || !cubeObj.get("faces").isJsonObject()) {
            return map;
        }
        JsonObject facesObj = cubeObj.getAsJsonObject("faces");
        for (String dir : List.of("north", "south", "east", "west", "up", "down")) {
            JsonArray uv;
            JsonObject f;
            if (!facesObj.has(dir) || !facesObj.get(dir).isJsonObject() || !(f = facesObj.getAsJsonObject(dir)).has("uv") || !f.get("uv").isJsonArray() || (uv = f.getAsJsonArray("uv")).size() < 4) continue;
            map.put(dir, new FaceUV(uv.get(0).getAsFloat() / (float)texW, uv.get(1).getAsFloat() / (float)texH, uv.get(2).getAsFloat() / (float)texW, uv.get(3).getAsFloat() / (float)texH));
        }
        return map;
    }

    private static ParsedModel loadGlb(String fileName, Path path) throws Exception {
        byte[] fileBytes = Files.readAllBytes(path);
        ByteBuffer glb = ByteBuffer.wrap(fileBytes).order(ByteOrder.LITTLE_ENDIAN);
        if (glb.remaining() < 12) {
            throw new IllegalArgumentException("\u0424\u0430\u0439\u043b \u0441\u043b\u0438\u0448\u043a\u043e\u043c \u043c\u0430\u043b\u0435\u043d\u044c\u043a\u0438\u0439 \u0434\u043b\u044f GLB");
        }
        int magic = glb.getInt();
        int version = glb.getInt();
        int totalLength = glb.getInt();
        if (magic != 1179937895) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u0430\u044f \u0441\u0438\u0433\u043d\u0430\u0442\u0443\u0440\u0430 GLB");
        }
        if (version != 2) {
            throw new IllegalArgumentException("\u041f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u0442\u0441\u044f GLB \u0432\u0435\u0440\u0441\u0438\u0438 2");
        }
        if (totalLength > fileBytes.length || totalLength < 12) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u0430\u044f \u0434\u043b\u0438\u043d\u0430 GLB");
        }
        JsonObject root = null;
        byte[] binaryData = new byte[]{};
        while (glb.position() + 8 <= totalLength) {
            int chunkLength = glb.getInt();
            int chunkType = glb.getInt();
            if (chunkLength < 0 || chunkLength > glb.remaining() || glb.position() + chunkLength > totalLength) {
                throw new IllegalArgumentException("\u041f\u043e\u0432\u0440\u0435\u0436\u0434\u0451\u043d\u043d\u044b\u0439 GLB chunk");
            }
            byte[] chunk = new byte[chunkLength];
            glb.get(chunk);
            if (chunkType == 1313821514) {
                String json = new String(chunk, StandardCharsets.UTF_8).trim();
                root = JsonParser.parseString((String)json).getAsJsonObject();
                continue;
            }
            if (chunkType != 5130562) continue;
            binaryData = chunk;
        }
        if (root == null) {
            throw new IllegalArgumentException("\u0412 GLB \u043e\u0442\u0441\u0443\u0442\u0441\u0442\u0432\u0443\u0435\u0442 JSON chunk");
        }
        ArrayList<byte[]> buffers = new ArrayList<byte[]>();
        if (root.has("buffers") && root.get("buffers").isJsonArray()) {
            JsonArray bufferArray = root.getAsJsonArray("buffers");
            for (int i = 0; i < bufferArray.size(); ++i) {
                JsonObject bufferObj = bufferArray.get(i).getAsJsonObject();
                byte[] data = bufferObj.has("uri") ? CosmeticModelLoader.readUri(bufferObj.get("uri").getAsString(), path.getParent()) : binaryData;
                buffers.add(data);
            }
        } else {
            buffers.add(binaryData);
        }
        List<net.minecraft.resources.Identifier> imageTextures = CosmeticModelLoader.loadGlbImages(root, buffers, path);
        ArrayList<MeshPrimitive> meshes = new ArrayList<MeshPrimitive>();
        if (!root.has("meshes") || !root.get("meshes").isJsonArray()) {
            throw new IllegalArgumentException("\u0412 GLB \u043e\u0442\u0441\u0443\u0442\u0441\u0442\u0432\u0443\u044e\u0442 meshes");
        }
        JsonArray gltfMeshes = root.getAsJsonArray("meshes");
        if (root.has("nodes") && root.get("nodes").isJsonArray()) {
            JsonArray nodes = root.getAsJsonArray("nodes");
            HashSet<Integer> visited = new HashSet<Integer>();
            if (root.has("scenes") && root.get("scenes").isJsonArray()) {
                JsonObject scene;
                int sceneIndex;
                JsonArray scenes = root.getAsJsonArray("scenes");
                int n = sceneIndex = root.has("scene") ? root.get("scene").getAsInt() : 0;
                if (sceneIndex >= 0 && sceneIndex < scenes.size() && (scene = scenes.get(sceneIndex).getAsJsonObject()).has("nodes")) {
                    for (JsonElement node : scene.getAsJsonArray("nodes")) {
                        CosmeticModelLoader.loadNode(node.getAsInt(), nodes, gltfMeshes, buffers, root, imageTextures, new Matrix4f(), meshes, visited, 0);
                    }
                }
            }
            if (meshes.isEmpty()) {
                visited.clear();
                for (int i = 0; i < nodes.size(); ++i) {
                    CosmeticModelLoader.loadNode(i, nodes, gltfMeshes, buffers, root, imageTextures, new Matrix4f(), meshes, visited, 0);
                }
            }
        } else {
            for (int i = 0; i < gltfMeshes.size(); ++i) {
                CosmeticModelLoader.loadMesh(gltfMeshes.get(i).getAsJsonObject(), new Matrix4f(), buffers, root, imageTextures, meshes);
            }
        }
        if (meshes.isEmpty()) {
            throw new IllegalArgumentException("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043d\u0430\u0439\u0442\u0438 \u0433\u0435\u043e\u043c\u0435\u0442\u0440\u0438\u044e \u0432 GLB");
        }
        return new ParsedModel(fileName, WHITE_FALLBACK, 64, 64, new ArrayList<CubeElement>(), meshes);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void loadNode(int nodeIndex, JsonArray nodes, JsonArray gltfMeshes, List<byte[]> buffers, JsonObject root, List<net.minecraft.resources.Identifier> imageTextures, Matrix4f parentTransform, List<MeshPrimitive> output, Set<Integer> visited, int depth) {
        if (depth > 100) {
            return;
        }
        if (nodeIndex < 0 || nodeIndex >= nodes.size()) {
            return;
        }
        if (!visited.add(nodeIndex)) {
            return;
        }
        try {
            int meshIndex;
            JsonObject node = nodes.get(nodeIndex).getAsJsonObject();
            Matrix4f local = new Matrix4f();
            if (node.has("matrix") && node.get("matrix").isJsonArray()) {
                JsonArray arr = node.getAsJsonArray("matrix");
                if (arr.size() < 16) {
                    return;
                }
                float[] values = new float[16];
                for (int i = 0; i < 16; ++i) {
                    values[i] = arr.get(i).getAsFloat();
                }
                local.set(values);
            } else {
                if (node.has("translation")) {
                    JsonArray t = node.getAsJsonArray("translation");
                    local.translate(t.get(0).getAsFloat(), t.get(1).getAsFloat(), t.get(2).getAsFloat());
                }
                if (node.has("rotation")) {
                    JsonArray r = node.getAsJsonArray("rotation");
                    Quaternionf q = new Quaternionf(r.get(0).getAsFloat(), r.get(1).getAsFloat(), r.get(2).getAsFloat(), r.get(3).getAsFloat());
                    local.rotate((Quaternionfc)q);
                }
                if (node.has("scale")) {
                    JsonArray s = node.getAsJsonArray("scale");
                    local.scale(s.get(0).getAsFloat(), s.get(1).getAsFloat(), s.get(2).getAsFloat());
                }
            }
            Matrix4f world = new Matrix4f((Matrix4fc)parentTransform).mul((Matrix4fc)local);
            if (node.has("mesh") && (meshIndex = node.get("mesh").getAsInt()) >= 0 && meshIndex < gltfMeshes.size()) {
                CosmeticModelLoader.loadMesh(gltfMeshes.get(meshIndex).getAsJsonObject(), world, buffers, root, imageTextures, output);
            }
            if (node.has("children") && node.get("children").isJsonArray()) {
                for (JsonElement child : node.getAsJsonArray("children")) {
                    CosmeticModelLoader.loadNode(child.getAsInt(), nodes, gltfMeshes, buffers, root, imageTextures, world, output, visited, depth + 1);
                }
            }
        }
        finally {
            visited.remove(nodeIndex);
        }
    }

    private static void loadMesh(JsonObject mesh, Matrix4f transform, List<byte[]> buffers, JsonObject root, List<net.minecraft.resources.Identifier> imageTextures, List<MeshPrimitive> output) {
        if (!mesh.has("primitives")) {
            return;
        }
        JsonArray primitives = mesh.getAsJsonArray("primitives");
        for (JsonElement primitiveElement : primitives) {
            if (!primitiveElement.isJsonObject()) continue;
            try {
                int i;
                int[] indices;
                float[] positions;
                JsonObject attributes;
                int mode;
                JsonObject primitive = primitiveElement.getAsJsonObject();
                int n = mode = primitive.has("mode") ? primitive.get("mode").getAsInt() : 4;
                if (mode != 4 && mode != 5 && mode != 6 || !primitive.has("attributes") || !(attributes = primitive.getAsJsonObject("attributes")).has("POSITION") || (positions = CosmeticModelLoader.readFloatAccessor(root, buffers, attributes.get("POSITION").getAsInt(), 3)).length < 3) continue;
                int vertexCount = positions.length / 3;
                float[] uv = new float[vertexCount * 2];
                if (attributes.has("TEXCOORD_0")) {
                    float[] loadedUv = CosmeticModelLoader.readFloatAccessor(root, buffers, attributes.get("TEXCOORD_0").getAsInt(), 2);
                    System.arraycopy(loadedUv, 0, uv, 0, Math.min(loadedUv.length, uv.length));
                }
                if (primitive.has("indices")) {
                    indices = CosmeticModelLoader.readIndexAccessor(root, buffers, primitive.get("indices").getAsInt());
                } else {
                    indices = new int[vertexCount];
                    for (i = 0; i < vertexCount; ++i) {
                        indices[i] = i;
                    }
                }
                indices = CosmeticModelLoader.convertTriangles(indices, mode);
                if (indices.length < 3) continue;
                for (i = 0; i < positions.length; i += 3) {
                    Vector3f vertex = new Vector3f(positions[i], positions[i + 1], positions[i + 2]);
                    transform.transformPosition(vertex);
                    positions[i] = vertex.x * 16.0f;
                    positions[i + 1] = vertex.y * 16.0f;
                    positions[i + 2] = vertex.z * 16.0f;
                }
                net.minecraft.resources.Identifier texture = WHITE_FALLBACK;
                if (primitive.has("material")) {
                    int materialIndex = primitive.get("material").getAsInt();
                    if (root.has("materials") && root.get("materials").isJsonArray()) {
                        JsonObject pbr;
                        JsonObject material;
                        JsonArray materials = root.getAsJsonArray("materials");
                        if (materialIndex >= 0 && materialIndex < materials.size() && (material = materials.get(materialIndex).getAsJsonObject()).has("pbrMetallicRoughness") && (pbr = material.getAsJsonObject("pbrMetallicRoughness")).has("baseColorTexture")) {
                            JsonObject baseTexture = pbr.getAsJsonObject("baseColorTexture");
                            int textureIndex = baseTexture.get("index").getAsInt();
                            if (root.has("textures") && root.get("textures").isJsonArray()) {
                                JsonArray textures = root.getAsJsonArray("textures");
                                if (textureIndex >= 0 && textureIndex < textures.size()) {
                                    int sourceIndex;
                                    JsonObject textureObject = textures.get(textureIndex).getAsJsonObject();
                                    int n2 = sourceIndex = textureObject.has("source") ? textureObject.get("source").getAsInt() : -1;
                                    if (sourceIndex >= 0 && sourceIndex < imageTextures.size()) {
                                        texture = imageTextures.get(sourceIndex);
                                    }
                                }
                            }
                        }
                    }
                }
                output.add(new MeshPrimitive(positions, uv, indices, texture));
            }
            catch (Exception e) {
                System.err.println("[BoryaSkinEditor] \u041e\u0448\u0438\u0431\u043a\u0430 \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0438 GLB primitive");
                e.printStackTrace();
            }
        }
    }

    private static int[] convertTriangles(int[] source, int mode) {
        if (mode == 4) {
            return source;
        }
        ArrayList<Integer> result = new ArrayList<Integer>();
        if (mode == 5) {
            int i = 0;
            while (i + 2 < source.length) {
                if ((i & 1) == 0) {
                    result.add(source[i]);
                    result.add(source[i + 1]);
                    result.add(source[i + 2]);
                } else {
                    result.add(source[i + 1]);
                    result.add(source[i]);
                    result.add(source[i + 2]);
                }
                ++i;
            }
        } else if (mode == 6) {
            int i = 1;
            while (i + 1 < source.length) {
                result.add(source[0]);
                result.add(source[i]);
                result.add(source[i + 1]);
                ++i;
            }
        }
        int[] converted = new int[result.size()];
        for (int i = 0; i < result.size(); ++i) {
            converted[i] = (Integer)result.get(i);
        }
        return converted;
    }

    private static float[] readFloatAccessor(JsonObject root, List<byte[]> buffers, int accessorIndex, int components) {
        int bufferIndex;
        JsonArray accessors = root.getAsJsonArray("accessors");
        JsonArray views = root.getAsJsonArray("bufferViews");
        if (accessorIndex < 0 || accessorIndex >= accessors.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 accessor index");
        }
        JsonObject accessor = accessors.get(accessorIndex).getAsJsonObject();
        int count = accessor.get("count").getAsInt();
        int componentType = accessor.get("componentType").getAsInt();
        if (!accessor.has("bufferView")) {
            throw new IllegalArgumentException("Accessor \u0431\u0435\u0437 bufferView \u043d\u0435 \u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u0442\u0441\u044f");
        }
        int viewIndex = accessor.get("bufferView").getAsInt();
        if (viewIndex < 0 || viewIndex >= views.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 bufferView index");
        }
        JsonObject view = views.get(viewIndex).getAsJsonObject();
        int n = bufferIndex = view.has("buffer") ? view.get("buffer").getAsInt() : 0;
        if (bufferIndex < 0 || bufferIndex >= buffers.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 buffer index");
        }
        byte[] data = buffers.get(bufferIndex);
        int viewOffset = view.has("byteOffset") ? view.get("byteOffset").getAsInt() : 0;
        int accessorOffset = accessor.has("byteOffset") ? accessor.get("byteOffset").getAsInt() : 0;
        int componentSize = CosmeticModelLoader.componentSize(componentType);
        int stride = view.has("byteStride") ? view.get("byteStride").getAsInt() : components * componentSize;
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        float[] result = new float[count * components];
        boolean normalized = accessor.has("normalized") && accessor.get("normalized").getAsBoolean();
        for (int i = 0; i < count; ++i) {
            for (int c = 0; c < components; ++c) {
                int offset = viewOffset + accessorOffset + i * stride + c * componentSize;
                if (offset < 0 || offset + componentSize > data.length) {
                    throw new IllegalArgumentException("Accessor \u0432\u044b\u0445\u043e\u0434\u0438\u0442 \u0437\u0430 \u0433\u0440\u0430\u043d\u0438\u0446\u044b \u0431\u0443\u0444\u0435\u0440\u0430");
                }
                result[i * components + c] = CosmeticModelLoader.readComponentAsFloat(buffer, offset, componentType, normalized);
            }
        }
        return result;
    }

    private static int[] readIndexAccessor(JsonObject root, List<byte[]> buffers, int accessorIndex) {
        int bufferIndex;
        JsonArray accessors = root.getAsJsonArray("accessors");
        JsonArray views = root.getAsJsonArray("bufferViews");
        if (accessorIndex < 0 || accessorIndex >= accessors.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 index accessor");
        }
        JsonObject accessor = accessors.get(accessorIndex).getAsJsonObject();
        int count = accessor.get("count").getAsInt();
        int componentType = accessor.get("componentType").getAsInt();
        if (!accessor.has("bufferView")) {
            throw new IllegalArgumentException("Accessor \u0438\u043d\u0434\u0435\u043a\u0441\u043e\u0432 \u0431\u0435\u0437 bufferView");
        }
        int viewIndex = accessor.get("bufferView").getAsInt();
        if (viewIndex < 0 || viewIndex >= views.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 index bufferView");
        }
        JsonObject view = views.get(viewIndex).getAsJsonObject();
        int n = bufferIndex = view.has("buffer") ? view.get("buffer").getAsInt() : 0;
        if (bufferIndex < 0 || bufferIndex >= buffers.size()) {
            throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 index buffer");
        }
        byte[] data = buffers.get(bufferIndex);
        int viewOffset = view.has("byteOffset") ? view.get("byteOffset").getAsInt() : 0;
        int accessorOffset = accessor.has("byteOffset") ? accessor.get("byteOffset").getAsInt() : 0;
        int size = CosmeticModelLoader.componentSize(componentType);
        int stride = view.has("byteStride") ? view.get("byteStride").getAsInt() : size;
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int[] result = new int[count];
        for (int i = 0; i < count; ++i) {
            int offset = viewOffset + accessorOffset + i * stride;
            if (offset < 0 || offset + size > data.length) {
                throw new IllegalArgumentException("\u0418\u043d\u0434\u0435\u043a\u0441\u044b \u0432\u044b\u0445\u043e\u0434\u044f\u0442 \u0437\u0430 \u0433\u0440\u0430\u043d\u0438\u0446\u044b \u0431\u0443\u0444\u0435\u0440\u0430");
            }
            result[i] = CosmeticModelLoader.readComponentAsInt(buffer, offset, componentType);
        }
        return result;
    }

    private static int componentSize(int type) {
        return switch (type) {
            case 5120, 5121 -> 1;
            case 5122, 5123 -> 2;
            case 5125, 5126 -> 4;
            default -> throw new IllegalArgumentException("\u041d\u0435\u0438\u0437\u0432\u0435\u0441\u0442\u043d\u044b\u0439 componentType: " + type);
        };
    }

    private static float readComponentAsFloat(ByteBuffer buffer, int offset, int type, boolean normalized) {
        return switch (type) {
            case 5126 -> buffer.getFloat(offset);
            case 5121 -> {
                int value = buffer.get(offset) & 0xFF;
                if (normalized) {
                    yield (float)value / 255.0f;
                }
                yield value;
            }
            case 5123 -> {
                int value = buffer.getShort(offset) & 0xFFFF;
                if (normalized) {
                    yield (float)value / 65535.0f;
                }
                yield value;
            }
            case 5125 -> {
                long value = Integer.toUnsignedLong(buffer.getInt(offset));
                if (normalized) {
                    yield (float)((double)value / 4.294967295E9);
                }
                yield value;
            }
            case 5120 -> {
                byte value = buffer.get(offset);
                if (normalized) {
                    yield Math.max((float)value / 127.0f, -1.0f);
                }
                yield value;
            }
            case 5122 -> {
                short value = buffer.getShort(offset);
                if (normalized) {
                    yield Math.max((float)value / 32767.0f, -1.0f);
                }
                yield value;
            }
            default -> throw new IllegalArgumentException("\u041d\u0435\u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u043c\u044b\u0439 \u0442\u0438\u043f \u043a\u043e\u043c\u043f\u043e\u043d\u0435\u043d\u0442\u0430");
        };
    }

    private static int readComponentAsInt(ByteBuffer buffer, int offset, int type) {
        return switch (type) {
            case 5121 -> buffer.get(offset) & 0xFF;
            case 5123 -> buffer.getShort(offset) & 0xFFFF;
            case 5125 -> buffer.getInt(offset);
            default -> throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 \u0442\u0438\u043f \u0438\u043d\u0434\u0435\u043a\u0441\u043e\u0432: " + type);
        };
    }

    private static List<net.minecraft.resources.Identifier> loadGlbImages(JsonObject root, List<byte[]> buffers, Path modelPath) {
        ArrayList<net.minecraft.resources.Identifier> result = new ArrayList<net.minecraft.resources.Identifier>();
        if (!root.has("images") || !root.get("images").isJsonArray()) {
            return result;
        }
        JsonArray images = root.getAsJsonArray("images");
        for (JsonElement element : images) {
            try {
                byte[] bytes;
                JsonObject image = element.getAsJsonObject();
                if (image.has("uri")) {
                    bytes = CosmeticModelLoader.readUri(image.get("uri").getAsString(), modelPath.getParent());
                } else if (image.has("bufferView")) {
                    int bufferIndex;
                    int viewIndex = image.get("bufferView").getAsInt();
                    JsonArray views = root.getAsJsonArray("bufferViews");
                    if (viewIndex < 0 || viewIndex >= views.size()) {
                        throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 image bufferView");
                    }
                    JsonObject view = views.get(viewIndex).getAsJsonObject();
                    int n = bufferIndex = view.has("buffer") ? view.get("buffer").getAsInt() : 0;
                    if (bufferIndex < 0 || bufferIndex >= buffers.size()) {
                        throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 image buffer");
                    }
                    byte[] source = buffers.get(bufferIndex);
                    int offset = view.has("byteOffset") ? view.get("byteOffset").getAsInt() : 0;
                    int length = view.get("byteLength").getAsInt();
                    if (offset < 0 || length < 0 || offset + length > source.length) {
                        throw new IllegalArgumentException("Image bufferView \u0432\u044b\u0445\u043e\u0434\u0438\u0442 \u0437\u0430 \u0433\u0440\u0430\u043d\u0438\u0446\u044b");
                    }
                    bytes = Arrays.copyOfRange(source, offset, offset + length);
                } else {
                    result.add(WHITE_FALLBACK);
                    continue;
                }
                result.add(CosmeticModelLoader.registerTexture(bytes));
            }
            catch (Exception e) {
                System.err.println("[BoryaSkinEditor] \u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0437\u0430\u0433\u0440\u0443\u0437\u0438\u0442\u044c \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u0443 GLB");
                e.printStackTrace();
                result.add(WHITE_FALLBACK);
            }
        }
        return result;
    }

    private static byte[] readUri(String uri, Path folder) throws Exception {
        if (uri.startsWith("data:")) {
            int comma = uri.indexOf(44);
            if (comma < 0) {
                throw new IllegalArgumentException("\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 data URI");
            }
            String metadata = uri.substring(0, comma);
            String content = uri.substring(comma + 1);
            if (metadata.contains(";base64")) {
                return Base64.getDecoder().decode(content);
            }
            String decoded = URLDecoder.decode(content.replace("+", "%2B"), StandardCharsets.UTF_8);
            return decoded.getBytes(StandardCharsets.UTF_8);
        }
        Path file = folder.resolve(uri).normalize();
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            throw new IllegalArgumentException("\u041d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u0430 \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u0430: " + uri);
        }
        return Files.readAllBytes(file);
    }

    private static net.minecraft.resources.Identifier registerTexture(byte[] bytes) throws Exception {
        com.mojang.blaze3d.platform.NativeImage image;
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null) {
            return WHITE_FALLBACK;
        }
        try {
            image = com.mojang.blaze3d.platform.NativeImage.read((InputStream)new ByteArrayInputStream(bytes));
        }
        catch (Exception notPng) {
            BufferedImage buffered = ImageIO.read(new ByteArrayInputStream(bytes));
            if (buffered == null) {
                throw new IllegalArgumentException("\u041d\u0435\u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u043c\u044b\u0439 \u0444\u043e\u0440\u043c\u0430\u0442 \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u044b");
            }
            image = CosmeticModelLoader.toNativeImage(buffered);
        }
        net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"borya_skin_editor", (String)("cosmetic_tex_" + texCounter++));
        client.getTextureManager().register(id, new net.minecraft.client.renderer.texture.DynamicTexture(id::toString, image));
        OWNED_TEXTURES.add(id);
        return id;
    }

    private static com.mojang.blaze3d.platform.NativeImage toNativeImage(BufferedImage source) {
        int w = source.getWidth();
        int h = source.getHeight();
        com.mojang.blaze3d.platform.NativeImage out = new com.mojang.blaze3d.platform.NativeImage(w, h, true);
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int argb = source.getRGB(x, y);
                out.setPixel(x, y, argb);
            }
        }
        return out;
    }

    private static net.minecraft.resources.Identifier loadTexture(String fileName, Path modelPath, JsonObject root) {
        try {
            String src;
            int comma;
            JsonObject tex0;
            JsonArray textures;
            if (root.has("textures") && root.get("textures").isJsonArray() && !(textures = root.getAsJsonArray("textures")).isEmpty() && textures.get(0).isJsonObject() && (tex0 = textures.get(0).getAsJsonObject()).has("source") && (comma = (src = tex0.get("source").getAsString()).indexOf(44)) >= 0) {
                byte[] bytes = Base64.getDecoder().decode(src.substring(comma + 1));
                return CosmeticModelLoader.registerTexture(bytes);
            }
            String baseName = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(46)) : fileName;
            Path pngSibling = modelPath.getParent().resolve(baseName + ".png");
            if (Files.isRegularFile(pngSibling, new LinkOption[0])) {
                return CosmeticModelLoader.registerTexture(Files.readAllBytes(pngSibling));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return WHITE_FALLBACK;
    }

    public static void clearCache() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client != null) {
            for (net.minecraft.resources.Identifier id : OWNED_TEXTURES) {
                client.getTextureManager().release(id);
            }
        }
        OWNED_TEXTURES.clear();
        CACHE.clear();
        FAILED.clear();
    }

    public static void renderModel(ParsedModel model, com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers consumers, int light, int tintRgb) {
        if (model == null) {
            return;
        }
        if (model.cubes.isEmpty() && model.meshes.isEmpty()) {
            return;
        }
        int r = tintRgb >> 16 & 0xFF;
        int g = tintRgb >> 8 & 0xFF;
        int b = tintRgb & 0xFF;
        int argb = 0xFF000000 | r << 16 | g << 8 | b;
        if (!model.cubes.isEmpty()) {
            CosmeticModelLoader.renderCubes(model, matrices, consumers, light, argb);
        }
        if (!model.meshes.isEmpty()) {
            CosmeticModelLoader.renderMeshes(model, matrices, consumers, light, -1);
        }
    }

    private static void renderCubes(ParsedModel model, com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers consumers, int light, int argb) {
        com.mojang.blaze3d.vertex.VertexConsumer vc = consumers.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout((net.minecraft.resources.Identifier)model.textureId));
        matrices.pushPose();
        matrices.scale(0.0625f, -0.0625f, 0.0625f);
        matrices.translate(-8.0f, 0.0f, -8.0f);
        for (CubeElement c : model.cubes) {
            matrices.pushPose();
            matrices.translate(c.originX, c.originY, c.originZ);
            if (c.rotZ != 0.0f) {
                matrices.rotate(com.mojang.math.Axis.ZP.rotationDegrees(c.rotZ));
            }
            if (c.rotY != 0.0f) {
                matrices.rotate(com.mojang.math.Axis.YP.rotationDegrees(c.rotY));
            }
            if (c.rotX != 0.0f) {
                matrices.rotate(com.mojang.math.Axis.XP.rotationDegrees(c.rotX));
            }
            matrices.translate(-c.originX, -c.originY, -c.originZ);
            com.mojang.blaze3d.vertex.PoseStack.Pose entry = matrices.last();
            Matrix4f mat = entry.pose();
            CosmeticModelLoader.drawQuad(vc, entry, mat, c.fromX, c.toY, c.fromZ, c.toX, c.fromY, c.fromZ, 0.0f, 0.0f, -1.0f, c.faces.get("north"), argb, light);
            CosmeticModelLoader.drawQuad(vc, entry, mat, c.toX, c.toY, c.toZ, c.fromX, c.fromY, c.toZ, 0.0f, 0.0f, 1.0f, c.faces.get("south"), argb, light);
            CosmeticModelLoader.drawQuad(vc, entry, mat, c.fromX, c.toY, c.toZ, c.fromX, c.fromY, c.fromZ, -1.0f, 0.0f, 0.0f, c.faces.get("west"), argb, light);
            CosmeticModelLoader.drawQuad(vc, entry, mat, c.toX, c.toY, c.fromZ, c.toX, c.fromY, c.toZ, 1.0f, 0.0f, 0.0f, c.faces.get("east"), argb, light);
            CosmeticModelLoader.drawTopBottom(vc, entry, mat, c.fromX, c.toY, c.toZ, c.toX, c.toY, c.fromZ, 0.0f, 1.0f, 0.0f, c.faces.get("up"), argb, light);
            CosmeticModelLoader.drawTopBottom(vc, entry, mat, c.fromX, c.fromY, c.fromZ, c.toX, c.fromY, c.toZ, 0.0f, -1.0f, 0.0f, c.faces.get("down"), argb, light);
            matrices.popPose();
        }
        matrices.popPose();
    }

    private static void renderMeshes(ParsedModel model, com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers consumers, int light, int argb) {
        matrices.pushPose();
        matrices.scale(0.0625f, -0.0625f, 0.0625f);
        for (MeshPrimitive mesh : model.meshes) {
            net.minecraft.resources.Identifier texture = mesh.textureId != null ? mesh.textureId : WHITE_FALLBACK;
            com.mojang.blaze3d.vertex.VertexConsumer vc = consumers.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout((net.minecraft.resources.Identifier)texture));
            com.mojang.blaze3d.vertex.PoseStack.Pose entry = matrices.last();
            Matrix4f mat = entry.pose();
            float[] p = mesh.positions;
            float[] uv = mesh.texCoords;
            int[] indices = mesh.indices;
            int i = 0;
            while (i + 2 < indices.length) {
                int a = indices[i];
                int b = indices[i + 1];
                int c = indices[i + 2];
                if (CosmeticModelLoader.validVertex(a, p) && CosmeticModelLoader.validVertex(b, p) && CosmeticModelLoader.validVertex(c, p)) {
                    int pa = a * 3;
                    int pb = b * 3;
                    int pc = c * 3;
                    Vector3f va = new Vector3f(p[pa], p[pa + 1], p[pa + 2]);
                    Vector3f vb = new Vector3f(p[pb], p[pb + 1], p[pb + 2]);
                    Vector3f vcPos = new Vector3f(p[pc], p[pc + 1], p[pc + 2]);
                    Vector3f normal = vb.sub((Vector3fc)va, new Vector3f()).cross((Vector3fc)vcPos.sub((Vector3fc)va, new Vector3f()));
                    if (normal.lengthSquared() > 1.0E-12f) {
                        normal.normalize();
                    } else {
                        normal.set(0.0f, 1.0f, 0.0f);
                    }
                    Vector3f transformedNormal = entry.transformNormal(normal.x, normal.y, normal.z, new Vector3f());
                    CosmeticModelLoader.drawMeshVertex(vc, mat, p, uv, a, transformedNormal, argb, light);
                    CosmeticModelLoader.drawMeshVertex(vc, mat, p, uv, b, transformedNormal, argb, light);
                    CosmeticModelLoader.drawMeshVertex(vc, mat, p, uv, c, transformedNormal, argb, light);
                    CosmeticModelLoader.drawMeshVertex(vc, mat, p, uv, c, transformedNormal, argb, light);
                }
                i += 3;
            }
        }
        matrices.popPose();
    }

    private static boolean validVertex(int index, float[] positions) {
        return index >= 0 && index * 3 + 2 < positions.length;
    }

    private static void drawMeshVertex(com.mojang.blaze3d.vertex.VertexConsumer vc, Matrix4f mat, float[] positions, float[] uv, int index, Vector3f normal, int argb, int light) {
        int p = index * 3;
        int t = index * 2;
        float u = t < uv.length ? uv[t] : 0.0f;
        float v = t + 1 < uv.length ? uv[t + 1] : 0.0f;
        vc.addVertex(mat, positions[p], positions[p + 1], positions[p + 2]).setColor(argb).setUv(u, v).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normal.x, normal.y, normal.z);
    }

    private static void drawQuad(com.mojang.blaze3d.vertex.VertexConsumer vc, com.mojang.blaze3d.vertex.PoseStack.Pose entry, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float nx, float ny, float nz, FaceUV uv, int argb, int light) {
        float u1 = uv != null ? uv.u1 : 0.0f;
        float v1 = uv != null ? uv.v1 : 0.0f;
        float u2 = uv != null ? uv.u2 : 1.0f;
        float v2 = uv != null ? uv.v2 : 1.0f;
        Vector3f n = entry.transformNormal(nx, ny, nz, new Vector3f());
        vc.addVertex(mat, x1, y1, z1).setColor(argb).setUv(u1, v1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x1, y2, z1).setColor(argb).setUv(u1, v2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x2, y2, z2).setColor(argb).setUv(u2, v2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x2, y1, z2).setColor(argb).setUv(u2, v1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
    }

    private static void drawTopBottom(com.mojang.blaze3d.vertex.VertexConsumer vc, com.mojang.blaze3d.vertex.PoseStack.Pose entry, Matrix4f mat, float x1, float y, float z1, float x2, float y2, float z2, float nx, float ny, float nz, FaceUV uv, int argb, int light) {
        float u1 = uv != null ? uv.u1 : 0.0f;
        float v1 = uv != null ? uv.v1 : 0.0f;
        float u2 = uv != null ? uv.u2 : 1.0f;
        float v2 = uv != null ? uv.v2 : 1.0f;
        Vector3f n = entry.transformNormal(nx, ny, nz, new Vector3f());
        vc.addVertex(mat, x1, y, z1).setColor(argb).setUv(u1, v1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x1, y, z2).setColor(argb).setUv(u1, v2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x2, y2, z2).setColor(argb).setUv(u2, v2).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
        vc.addVertex(mat, x2, y2, z1).setColor(argb).setUv(u2, v1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
    }

    public record ParsedModel(String fileName, net.minecraft.resources.Identifier textureId, int texWidth, int texHeight, List<CubeElement> cubes, List<MeshPrimitive> meshes) {
    }

    public record CubeElement(float fromX, float fromY, float fromZ, float toX, float toY, float toZ, float originX, float originY, float originZ, float rotX, float rotY, float rotZ, Map<String, FaceUV> faces) {
    }

    public record FaceUV(float u1, float v1, float u2, float v2) {
    }

    public record MeshPrimitive(float[] positions, float[] texCoords, int[] indices, net.minecraft.resources.Identifier textureId) {
    }
}

