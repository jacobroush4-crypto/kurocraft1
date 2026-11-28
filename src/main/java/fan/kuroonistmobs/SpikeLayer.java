package fan.kuroonistmobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Draws three red spikes on top of a mob's head. */
public class SpikeLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(KuroonistMobs.ID, "textures/spike.png");
    // Part names that can lead to a head in a model tree.
    private static final String[] PATH = {"root", "bone", "body", "upper_body", "body_front", "torso", "neck", "head_parts", "head", "real_head"};

    public SpikeLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible) return;
        M model = getParentModel();
        model.setupAnim(state); // pose the model so the spikes follow the head

        List<ModelPart> chain = new ArrayList<>();
        chain.add(model.root());
        boolean hasHead = find(model.root(), chain);

        poseStack.pushPose();
        // With a head: move into the head's space. Without one: use the whole model.
        if (hasHead) {
            for (ModelPart part : chain) part.translateAndRotate(poseStack);
        }

        // Pick the largest cube (the head itself, not ears or horns).
        float[] box = new float[6];
        float[] best = {-1};
        ModelPart target = hasHead ? chain.get(chain.size() - 1) : model.root();
        target.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (hasHead && !path.isEmpty()) return;
            float w = cube.maxX - cube.minX, h = cube.maxY - cube.minY, d = cube.maxZ - cube.minZ;
            if (w * h * d <= best[0]) return;
            best[0] = w * h * d;
            org.joml.Vector3f a = new org.joml.Vector3f(cube.minX / 16, cube.minY / 16, cube.minZ / 16);
            org.joml.Vector3f b = new org.joml.Vector3f(cube.maxX / 16, cube.maxY / 16, cube.maxZ / 16);
            if (!hasHead) { // include the offsets of the parts holding this cube
                pose.pose().transformPosition(a);
                pose.pose().transformPosition(b);
            }
            box[0] = Math.min(a.x, b.x); box[1] = Math.min(a.y, b.y); box[2] = Math.min(a.z, b.z);
            box[3] = Math.max(a.x, b.x); box[4] = Math.max(a.y, b.y); box[5] = Math.max(a.z, b.z);
        });

        if (best[0] >= 0) {
            float width = box[3] - box[0];
            float cx = (box[0] + box[3]) / 2, cz = (box[2] + box[5]) / 2, top = box[1]; // -Y is up
            float half = width * 0.14F, height = Math.max(width * 0.4F, 0.12F);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(TEXTURE), (pose, out) -> {
                spike(pose, out, cx - width * 0.32F, top, cz, half, height * 0.75F, light);
                spike(pose, out, cx, top, cz, half, height, light);
                spike(pose, out, cx + width * 0.32F, top, cz, half, height * 0.75F, light);
            });
        }
        poseStack.popPose();
    }

    /** Depth-first search for "head"; leaves the route to it in chain. */
    private static boolean find(ModelPart part, List<ModelPart> chain) {
        for (String name : PATH) {
            if (!part.hasChild(name)) continue;
            ModelPart child = part.getChild(name);
            chain.add(child);
            if (name.equals("head")) {
                if (child.hasChild("real_head")) chain.add(child.getChild("real_head"));
                return true;
            }
            if (name.equals("head_parts") && child.hasChild("head")) {
                chain.add(child.getChild("head"));
                return true;
            }
            if (find(child, chain)) return true;
            chain.remove(chain.size() - 1);
        }
        return false;
    }

    private static void spike(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, float r, float h, int light) {
        float[][] base = {{x - r, z - r}, {x + r, z - r}, {x + r, z + r}, {x - r, z + r}};
        for (int i = 0; i < 4; i++) {
            float[] a = base[i], b = base[(i + 1) % 4];
            // Both windings, so every side is visible. The repeated tip turns a quad into a triangle.
            float[][] face = {{a[0], y, a[1]}, {b[0], y, b[1]}, {x, y - h, z}, {x, y - h, z}};
            for (int v = 0; v < 4; v++) vertex(pose, out, face[v], light);
            for (int v = 3; v >= 0; v--) vertex(pose, out, face[v], light);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float[] p, int light) {
        out.addVertex(pose, p[0], p[1], p[2]).setColor(-1).setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, -1, 0);
    }
}
