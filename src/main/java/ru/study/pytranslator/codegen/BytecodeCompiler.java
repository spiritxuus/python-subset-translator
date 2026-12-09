package ru.study.pytranslator.codegen;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BytecodeCompiler {
    private static final String CLASS_NAME = "ru/study/pytranslator/generated/GeneratedProgram";

    public byte[] generateTestClass() {
        ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        classWriter.visit(Opcodes.V17, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, CLASS_NAME, null, "java/lang/Object", null);

        MethodVisitor constructor = classWriter.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        constructor.visitCode();
        constructor.visitVarInsn(Opcodes.ALOAD, 0);
        constructor.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        constructor.visitInsn(Opcodes.RETURN);
        constructor.visitMaxs(0,0);
        constructor.visitEnd();

        MethodVisitor main = classWriter.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
        main.visitCode();
        main.visitFieldInsn(Opcodes.GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
        main.visitIntInsn(Opcodes.BIPUSH, 10);
        main.visitIntInsn(Opcodes.BIPUSH, 20);
        main.visitInsn(Opcodes.IADD);
        main.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/io/PrintStream", "println", "(I)V", false);
        main.visitInsn(Opcodes.RETURN);
        main.visitMaxs(0, 0);
        main.visitEnd();

        classWriter.visitEnd();
        return classWriter.toByteArray();
    }

    public Path writeClassFile(byte[] bytecode, Path outputDirectory) throws IOException {
        if (bytecode == null) {
            throw new IllegalArgumentException("Байт-код не может быть null.");
        }

        Path classFile = outputDirectory.resolve("ru")
                .resolve("study")
                .resolve("pytranslator")
                .resolve("generated")
                .resolve("GeneratedProgram.class");

        Files.createDirectories(classFile.getParent());
        Files.write(classFile, bytecode);
        return classFile;
    }
}
