package dev.caleb.emfattachments.mixin;

import dev.caleb.emfattachments.client.SableSleepingPose;
import java.io.IOException;
import java.lang.reflect.Modifier;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class VoiceChatNameTagTest {
    @Test void aRotatedRidersIconFacesTheCameraWithoutMutatingIt() throws ReflectiveOperationException {
        Quaterniond ship = new Quaterniond().rotateXYZ(0.79, -1.12, 0.64);
        Quaternionf camera = new Quaternionf().rotateYXZ(-0.75f, 0.44f, -0.16f);
        Quaternionf originalCamera = new Quaternionf(camera);
        var billboard = VoiceChatNameTagMixin.class.getDeclaredMethod("emfattachments$billboard",
                Quaternionf.class, Quaterniondc.class);
        assertTrue(Modifier.isPrivate(billboard.getModifiers()), "Mixin requires private static helpers");
        billboard.setAccessible(true);
        Quaternionf localBillboard = (Quaternionf) billboard.invoke(null, camera, ship);
        Quaternionf drawn = new Quaternionf(ship).mul(localBillboard);
        for (Vector3f axis : new Vector3f[]{new Vector3f(0, 1, 0), new Vector3f(0, 0, 1)}) {
            assertTrue(drawn.transform(new Vector3f(axis)).equals(originalCamera.transform(new Vector3f(axis)), 1e-6f));
        }
        assertEquals(originalCamera, camera);
        assertSame(camera, billboard.invoke(null, camera, null));
    }

    @Test void aSleeperExemptedFromTheDispatcherRotationReturnsTheOriginalCamera() throws IOException {
        // The real sleep predicate, including bed direction and sublevel liveness, is exercised
        // in SableSleepingPoseTest. Check that the icon exits on this same predicate.
        ClassNode mixin = new ClassNode();
        try (var bytes = VoiceChatNameTagMixin.class.getResourceAsStream("VoiceChatNameTagMixin.class")) {
            assertNotNull(bytes);
            new ClassReader(bytes).accept(mixin, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        var handler = mixin.methods.stream().filter(m -> m.name.equals("emfattachments$faceCamera")).findFirst().orElseThrow();
        for (var instruction : handler.instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals(Type.getInternalName(SableSleepingPose.class))
                    && call.name.equals("keepsGeneralRotation")) {
                var branch = assertInstanceOf(JumpInsnNode.class, call.getNext());
                assertEquals(Opcodes.IFNE, branch.getOpcode());
                assertEquals(Opcodes.ALOAD, branch.getNext().getOpcode());
                assertEquals(Opcodes.ARETURN, branch.getNext().getNext().getOpcode());
                return;
            }
        }
        fail("Missing shared sleeping dispatcher predicate");
    }
}
