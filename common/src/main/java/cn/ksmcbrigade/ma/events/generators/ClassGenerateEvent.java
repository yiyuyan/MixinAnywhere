package cn.ksmcbrigade.ma.events.generators;

import org.objectweb.asm.tree.ClassNode;

public class ClassGenerateEvent {
    private final String name;
    private final ClassNode classNode;

    private boolean generated = false;

    public ClassGenerateEvent(String name, ClassNode classNode){
        this.name = name;
        this.classNode = classNode;
    }

    public boolean isGenerated() {
        return generated;
    }

    public void setGenerated(){
        generated = true;
    }

    public ClassNode getClassNode() {
        return classNode;
    }

    public String getName() {
        return name;
    }
}
