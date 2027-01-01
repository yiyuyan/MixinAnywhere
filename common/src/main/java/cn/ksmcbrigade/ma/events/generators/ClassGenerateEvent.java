package cn.ksmcbrigade.ma.events.generators;

import org.objectweb.asm.tree.ClassNode;

/**
 * The type Class generate event.To generate new classes.
 */
public class ClassGenerateEvent {
    private final String name;
    private final ClassNode classNode;

    private boolean generated = false;

    /**
     * Instantiates a new Class generate event.
     *
     * @param name      the name
     * @param classNode the class node
     */
    public ClassGenerateEvent(String name, ClassNode classNode){
        this.name = name;
        this.classNode = classNode;
    }

    /**
     * Is generated boolean.
     *
     * @return the boolean
     */
    public boolean isGenerated() {
        return generated;
    }

    /**
     * If you generated new classes,it must be true.
     */
    public void setGenerated(){
        generated = true;
    }

    /**
     * Gets class node.
     * There's only class's basic struct infos.
     * There's nothing about the body.
     *
     * @return the class node
     */
    public ClassNode getClassNode() {
        return classNode;
    }

    /**
     * Gets the class's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }
}
