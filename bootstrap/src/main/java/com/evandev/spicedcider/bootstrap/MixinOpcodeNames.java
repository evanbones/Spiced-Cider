package com.evandev.spicedcider.bootstrap;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.InputStream;
import java.lang.invoke.MethodHandles;

public class MixinOpcodeNames {
    private static final String PROPERTY = "spicedcider.mixinOpcodeCache";
    private static final String NEIGHBOUR = "org.spongepowered.asm.util.Constants";
    private static final String OWNER = "org/spongepowered/asm/util/Bytecode";
    private static final String METHOD = "getOpcodeName";
    private static final String DESCRIPTOR = "(I)Ljava/lang/String;";
    private static final String SLOW = "spicedcider$reflectiveOpcodeName";
    private static final String FIELD = "spicedcider$opcodeNames";
    private static final String FIELD_DESCRIPTOR = "[Ljava/lang/String;";
    private static final int SIZE = 256;

    public static void install() {
        if (!Boolean.parseBoolean(System.getProperty(PROPERTY, "true"))) return;
        try {
            Class<?> neighbour = Class.forName(NEIGHBOUR, false, MixinOpcodeNames.class.getClassLoader());
            byte[] original;
            try (InputStream stream = neighbour.getResourceAsStream("Bytecode.class")) {
                if (stream == null) return;
                original = stream.readAllBytes();
            }
            byte[] patched = patch(original);
            if (patched == null) return;
            MixinOpcodeNames.class.getModule().addReads(neighbour.getModule());
            MethodHandles.privateLookupIn(neighbour, MethodHandles.lookup()).defineClass(patched);
        } catch (Throwable ignored) {
        }
    }

    static byte[] patch(byte[] original) {
        ClassReader reader = new ClassReader(original);
        if (!OWNER.equals(reader.getClassName())) return null;
        ClassWriter writer = new ClassWriter(reader, 0);
        boolean[] state = new boolean[2];
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                if (name.equals(SLOW)) state[1] = true;
                if (name.equals(METHOD) && descriptor.equals(DESCRIPTOR) && (access & Opcodes.ACC_STATIC) != 0) {
                    state[0] = true;
                    return super.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC, SLOW, descriptor, signature, exceptions);
                }
                return super.visitMethod(access, name, descriptor, signature, exceptions);
            }

            @Override
            public void visitEnd() {
                if (state[0] && !state[1]) {
                    super.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC, FIELD, FIELD_DESCRIPTOR, null, null).visitEnd();
                    cached(super.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, METHOD, DESCRIPTOR, null, null));
                }
                super.visitEnd();
            }
        }, 0);
        return state[0] && !state[1] ? writer.toByteArray() : null;
    }

    private static void cached(MethodVisitor method) {
        Object[] withTable = {Opcodes.INTEGER, FIELD_DESCRIPTOR};
        Label hasTable = new Label();
        Label slow = new Label();
        Label miss = new Label();
        method.visitCode();
        method.visitFieldInsn(Opcodes.GETSTATIC, OWNER, FIELD, FIELD_DESCRIPTOR);
        method.visitVarInsn(Opcodes.ASTORE, 1);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitJumpInsn(Opcodes.IFNONNULL, hasTable);
        method.visitIntInsn(Opcodes.SIPUSH, SIZE);
        method.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/String");
        method.visitVarInsn(Opcodes.ASTORE, 1);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitFieldInsn(Opcodes.PUTSTATIC, OWNER, FIELD, FIELD_DESCRIPTOR);
        method.visitLabel(hasTable);
        method.visitFrame(Opcodes.F_FULL, 2, withTable, 0, new Object[0]);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitJumpInsn(Opcodes.IFLT, slow);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitIntInsn(Opcodes.SIPUSH, SIZE);
        method.visitJumpInsn(Opcodes.IF_ICMPGE, slow);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitInsn(Opcodes.AALOAD);
        method.visitInsn(Opcodes.DUP);
        method.visitJumpInsn(Opcodes.IFNULL, miss);
        method.visitInsn(Opcodes.ARETURN);
        method.visitLabel(miss);
        method.visitFrame(Opcodes.F_FULL, 2, withTable, 1, new Object[]{"java/lang/String"});
        method.visitInsn(Opcodes.POP);
        method.visitVarInsn(Opcodes.ALOAD, 1);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitMethodInsn(Opcodes.INVOKESTATIC, OWNER, SLOW, DESCRIPTOR, false);
        method.visitInsn(Opcodes.DUP_X2);
        method.visitInsn(Opcodes.AASTORE);
        method.visitInsn(Opcodes.ARETURN);
        method.visitLabel(slow);
        method.visitFrame(Opcodes.F_FULL, 2, withTable, 0, new Object[0]);
        method.visitVarInsn(Opcodes.ILOAD, 0);
        method.visitMethodInsn(Opcodes.INVOKESTATIC, OWNER, SLOW, DESCRIPTOR, false);
        method.visitInsn(Opcodes.ARETURN);
        method.visitMaxs(4, 2);
        method.visitEnd();
    }
}
