package dev.caleb.emfattachments.compat;

import com.bawnorton.mixinsquared.TargetHandler;
import com.google.gson.JsonParser;
import dev.leo.sableplayerragdoll.block.entity.RagdollPartBlockEntity;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.points.BeforeNew;
import org.spongepowered.asm.mixin.injection.selectors.ElementNode;
import org.spongepowered.asm.mixin.injection.selectors.ITargetSelector.Configure;
import org.spongepowered.asm.mixin.injection.struct.MemberInfo;
import org.spongepowered.asm.util.Annotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.spongepowered.asm.util.Annotations.getValue;

/** Checks declared sites in the supplied, untransformed game and mod jars, including upstream mixin handlers. */
class RegisteredMixinContractTest {
    @Test void renamedCuriosCallInvalidatesTheRegisteredTotemHook() throws IOException {
        ClassNode mixin = read("dev.caleb.emfattachments.mixin.FriendsAndFoesTotemMixin");
        ClassNode renderer = read(targets(mixin).getFirst());
        for (var method : renderer.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.equals("translateIfSneaking")) {
                    call.name = "renamedUpstream";
                }
            }
        }
        var failure = assertThrows(AssertionError.class, () -> check(mixin, renderer, 1));
        assertTrue(failure.getMessage().contains("emfattachments$followTorso") && failure.getMessage().contains("matched 0 sites"));
    }

    @TestFactory List<DynamicTest> registeredMixinsMatchDependencyBytecode() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        try (var stream = getClass().getResourceAsStream("/emfattachments.mixins.json")) {
            assertNotNull(stream);
            var config = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            int required = config.getAsJsonObject("injectors").get("defaultRequire").getAsInt();
            for (String section : List.of("mixins", "client")) {
                for (var entry : config.getAsJsonArray(section)) {
                    String name = entry.getAsString();
                    tests.add(DynamicTest.dynamicTest(name, () -> {
                        String mixinName = config.get("package").getAsString() + "." + name;
                        ClassNode mixin = read(mixinName);
                        for (String target : targets(mixin)) {
                            if (gatedOnLegacyRagdolls(name)) {
                                var plugin = new OptionalMixinPlugin(mod -> true, (mod, min) ->
                                        !mod.equals("sable_player_ragdoll") || ragdollVersion().compareTo(new DefaultArtifactVersion(min)) >= 0);
                                assertFalse(plugin.shouldApplyMixin(target, mixinName), "Legacy Ragdolls lacks cosmetic snapshots");
                            } else {
                                check(mixin, read(target), required);
                            }
                        }
                    }));
                }
            }
        }
        return tests;
    }

    private static boolean gatedOnLegacyRagdolls(String name) {
        return switch (name) {
            case "RagdollCosmeticAccess", "RagdollHeadwearRoutingMixin", "RagdollCuriosHeadwearRoutingMixin" ->
                    ragdollVersion().compareTo(new DefaultArtifactVersion("0.7.5")) < 0;
            default -> false;
        };
    }

    private static DefaultArtifactVersion ragdollVersion() {
        String version = RagdollPartBlockEntity.class.getPackage().getImplementationVersion();
        assertNotNull(version, "Missing Ragdolls implementation version in the test classpath");
        return new DefaultArtifactVersion(version);
    }

    private static ClassNode read(String name) throws IOException {
        try (var stream = RegisteredMixinContractTest.class.getResourceAsStream("/" + name.replace('.', '/') + ".class")) {
            assertNotNull(stream, "Missing dependency class " + name);
            ClassNode node = new ClassNode();
            new ClassReader(stream).accept(node, ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static List<String> targets(ClassNode mixin) {
        var annotation = Annotations.getInvisible(mixin, Mixin.class);
        assertNotNull(annotation, mixin.name);
        List<String> names = new ArrayList<>();
        for (Type target : Annotations.<Type>getValue(annotation, "value", true)) names.add(target.getInternalName());
        for (String target : Annotations.<String>getValue(annotation, "targets", true)) names.add(target.replace('.', '/'));
        assertFalse(names.isEmpty(), mixin.name);
        return names;
    }

    private static void check(ClassNode mixin, ClassNode target, int defaultRequire) throws IOException {
        for (MethodNode handler : mixin.methods) {
            String context = mixin.name + "." + handler.name + " -> " + target.name;
            var accessor = Annotations.getVisible(handler, Accessor.class);
            if (accessor != null) {
                String field = getValue(accessor, "value");
                var result = Type.getReturnType(handler.desc);
                String descriptor = (result.equals(Type.VOID_TYPE) ? Type.getArgumentTypes(handler.desc)[0] : result)
                        .getDescriptor();
                ClassNode owner = target;
                if (mixin.name.endsWith("/BetterCombatAttackAccessMixin")) {
                    owner = read("net/bettercombat/mixin/client/AbstractClientPlayerEntityMixin");
                    assertTrue(targets(owner).contains(target.name), context);
                }
                assertTrue(owner.fields.stream().anyMatch(f -> f.name.equals(field) && f.desc.equals(descriptor)),
                        context + " missing field " + field + ":" + descriptor);
            }
            var invoker = Annotations.getVisible(handler, Invoker.class);
            if (invoker != null) {
                String method = getValue(invoker, "value");
                assertTrue(target.methods.stream().anyMatch(m -> m.name.equals(method) && m.desc.equals(handler.desc)),
                        context + " missing method " + method + handler.desc);
            }
            if (handler.visibleAnnotations == null) continue;
            for (var injection : handler.visibleAnnotations) {
                if (!injection.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/")
                        && !injection.desc.startsWith("Lcom/llamalad7/mixinextras/injector/")) continue;
                assertTrue(getValue(injection, "slice", true).isEmpty(), context + " uses an unsupported instruction slice");
                int min = getValue(injection, "require", defaultRequire);
                int max = getValue(injection, "allow", -1);
                Set<AbstractInsnNode> sites = new HashSet<>();
                List<String> selectors = getValue(injection, "method", true);
                assertFalse(selectors.isEmpty(), context + " has an unsupported selector");
                for (String selector : selectors) {
                    ClassNode owner = target;
                    if (selector.equals("@MixinSquared:Handler")) {
                        var upstream = Annotations.getVisible(handler, TargetHandler.class);
                        assertNotNull(upstream, context);
                        owner = read(getValue(upstream, "mixin"));
                        assertTrue(targets(owner).contains(target.name), context + " targets a different class than " + owner.name);
                        selector = getValue(upstream, "name");
                    }
                    var member = MemberInfo.parse(selector, null).configure(Configure.SELECT_MEMBER);
                    int matchedMethods = 0;
                    for (MethodNode method : owner.methods) {
                        if (!member.match(ElementNode.of(owner, method)).isExactMatch()) continue;
                        matchedMethods++;
                        if (injection.desc.endsWith("/WrapMethod;")) {
                            sites.add(method.instructions.getFirst());
                        } else {
                            List<AnnotationNode> points = getValue(injection, "at", true);
                            assertFalse(points.isEmpty(), context + " has no injection point");
                            for (var point : points) sites.addAll(sites(method, point, injection, handler, context));
                        }
                        if (matchedMethods >= member.getMaxMatchCount()) break;
                    }
                    if (min > 0) assertTrue(matchedMethods > 0, context + " missing selector " + selector);
                }
                assertTrue(sites.size() >= min && (max < 0 || sites.size() <= max),
                        context + " matched " + sites.size() + " sites for " + selectors
                                + " (require=" + min + ", allow=" + max + ")");
            }
        }
    }

    private static List<AbstractInsnNode> sites(MethodNode method, AnnotationNode point, AnnotationNode injection,
                                               MethodNode handler, String context) {
        String kind = getValue(point, "value");
        String selector = getValue(point, "target", "");
        var member = MemberInfo.parse(selector, null);
        int opcode = getValue(point, "opcode", -1);
        int ordinal = getValue(point, "ordinal", -1);
        List<AbstractInsnNode> matches = new ArrayList<>();
        for (var insn : method.instructions) {
            int op = insn.getOpcode();
            boolean matched = switch (kind) {
                case "HEAD" -> insn == method.instructions.getFirst();
                case "RETURN", "TAIL" -> op == Type.getReturnType(method.desc).getOpcode(Opcodes.IRETURN);
                case "INVOKE" -> insn instanceof MethodInsnNode call
                        && member.matches(call.owner, call.name, call.desc).isExactMatch();
                case "FIELD" -> insn instanceof FieldInsnNode field && (opcode < 0 || opcode == op)
                        && member.matches(field.owner, field.name, field.desc).isExactMatch();
                case "NEW" -> insn instanceof TypeInsnNode allocation && op == Opcodes.NEW
                        && allocation.desc.equals(member.toCtorType())
                        && BeforeNew.findInitNodeFor(method.instructions, allocation, member.toCtorDesc()) != null;
                case "STORE" -> insn instanceof VarInsnNode store && namedStore(method, injection, handler, store);
                default -> throw new AssertionError(context + " has unsupported injection point " + kind);
            };
            if (matched) matches.add(insn);
        }
        if (kind.equals("TAIL") && !matches.isEmpty()) return List.of(matches.getLast());
        if (ordinal < 0) return matches;
        return ordinal < matches.size() ? List.of(matches.get(ordinal)) : List.of();
    }

    private static boolean namedStore(MethodNode method, AnnotationNode injection, MethodNode handler, VarInsnNode store) {
        Type type = Type.getReturnType(handler.desc);
        if (store.getOpcode() != type.getOpcode(Opcodes.ISTORE)) return false;
        List<String> names = getValue(injection, "name", true);
        assertFalse(names.isEmpty(), "Only named STORE discriminators are supported here");
        // The initial assignment can immediately precede the label that opens the variable's debug scope.
        var next = store.getNext();
        while (next != null && next.getOpcode() < 0) next = next.getNext();
        int index = method.instructions.indexOf(next);
        return method.localVariables.stream().anyMatch(v -> v.index == store.var && v.desc.equals(type.getDescriptor())
                && names.contains(v.name) && index >= method.instructions.indexOf(v.start)
                && index < method.instructions.indexOf(v.end));
    }
}
