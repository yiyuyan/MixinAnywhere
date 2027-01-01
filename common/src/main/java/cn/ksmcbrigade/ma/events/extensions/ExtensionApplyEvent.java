package cn.ksmcbrigade.ma.events.extensions;

import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import org.jetbrains.annotations.ApiStatus;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.struct.SourceMap;
import org.spongepowered.asm.mixin.transformer.ClassInfo;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;
import org.spongepowered.asm.util.Bytecode;

import java.io.OutputStream;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

/**
 * The type Extension apply event.
 */
@SuppressWarnings("unused")
public record ExtensionApplyEvent(Phase phase,ITargetClassContext context) {

    /**
     * Gets mixins through reflection.
     *
     * @return the mixins
     */
    @SuppressWarnings("unchecked")
    public SortedSet<IMixinInfo> getMixins() { //direct field
        return ReflectionUtils.getFieldValue(context,"mixins",SortedSet.class);
    }

    /**
     * Gets applied mixins.It is empty in most cases
     *
     * @return the applied mixins
     */
    public Set<IMixinInfo> getAppliedMixins() {
        return context.getClassInfo().getAppliedMixins();
    }

    /**
     * Gets the source map through reflection.
     * There is a file inside it: class node.
     *
     * @return the source map
     */
    public SourceMap getSourceMap() {
        return  ReflectionUtils.getFieldValue(context,"sourceMap",SourceMap.class);
    }

    /**
     * Get class info.
     * It doesn't take part in applying.
     * The meta of the class.
     *
     * @return the class info
     */
    public ClassInfo getClassInfo(){
        return context.getClassInfo();
    }

    /**
     * Gets class name.
     *
     * @return the class name
     */
    public String getClassName() {
        return context.getClassInfo().getClassName();
    }

    /**
     * Gets class simple name.
     *
     * @return the class simple name
     */
    public String getClassSimpleName() {
        return context.getClassInfo().getSimpleName();
    }

    /**
     * If there are mixin targets.
     *
     * @return the boolean
     */
    public boolean hasMixins() {
        return !getMixins().isEmpty();
    }

    /**
     * If there are mixin targets from the mixin config.
     * Has mixins from mixin config boolean.
     *
     * @param configFileName the config file name
     * @return the boolean
     */
    public boolean hasMixinsFromMixinConfig(String configFileName) {
        return getMixins().stream().anyMatch((i)->i.getConfig().getName().equals(configFileName));
    }

    /**
     * Has mixin target in hierarchy boolean.
     *
     * @return the boolean
     */
    public boolean hasMixinTargetInHierarchy(){
        return context.getClassInfo().hasMixinTargetInHierarchy();
    }

    /**
     * If it's a mixin class
     * Is mixin boolean.
     *
     * @return the boolean
     */
    public boolean isMixin(){
        return context.getClassInfo().isMixin();
    }

    /**
     * Is applied boolean.
     * Be false in most cases.
     *
     * @return the boolean
     */
    public boolean isApplied(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "applied", boolean.class));
    }

    /**
     * Is exported boolean.
     * Doesn't take part in exporting.
     *
     * @return the boolean
     */
    public boolean isExported(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "export", boolean.class));
    }

    /**
     * Is export forced boolean.
     * It is about with the class exportation.
     *
     * @return the boolean
     */
    public boolean isExportForced(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "forceExport", boolean.class));
    }

    /**
     * Sets force export.
     * Force export one class during POST_APPLY.
     * Valid only in Phase POST_APPLY.
     *
     * @param forceExport the force export
     * @return the force export
     */
    public boolean setForceExport(boolean forceExport) { //only in POST_APPLY,when the value is true,the class bytes will be exported
        ReflectionUtils.setFieldValue(context, "forceExport", forceExport);
        return isExportForced();
    }

    /**
     * Remove mixin bin name boolean.
     * The bin name = the simple name
     * Valid only in Phase PRE_APPLY.
     *
     * @param mixinClassSimpleName the mixin class simple name
     * @return the boolean
     */
    public boolean removeMixinBinName(String mixinClassSimpleName){ //only in PRE_APPLY, bin name = simple name
        return getMixins().removeIf((i)-> i.getName().equals(mixinClassSimpleName));
    }

    /**
     * Remove mixin full name boolean.
     * Valid only in Phase PRE_APPLY.
     *
     * @param mixinClassFullName the mixin class full name
     * @return the boolean
     */
    public boolean removeMixinFullName(String mixinClassFullName){ //only in PRE_APPLY
        return getMixins().removeIf((i)-> i.getClassName().equals(mixinClassFullName));
    }

    /**
     * Get mixin class full names list by the simple name.
     *
     * @param mixinClassSimpleName the mixin class simple name
     * @return the list
     */
    public List<String> getMixinClassFullNames(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).map(IMixinInfo::getClassName).toList();
    }

    /**
     * Get one mixin class full name string by the simple name.
     *
     * @param mixinClassSimpleName the mixin class simple name
     * @return the string
     */
    public String getMixinClassFullNameAny(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).findAny().orElseThrow().getClassName();
    }

    /**
     * Get mixin infos name list by the simple name.
     *
     * @param mixinClassSimpleName the mixin class simple name
     * @return the list
     */
    public List<IMixinInfo> getMixinInfosSimpleName(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).toList();
    }

    /**
     * Get one mixin info name mixin info by the simple name.
     *
     * @param mixinClassSimpleName the mixin class simple name
     * @return the mixin info
     */
    public IMixinInfo getMixinInfoSimpleName(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).findAny().orElseThrow();
    }

    /**
     * Get mixin infos name list by the full name such as \"cn.ksmcbrigade.ma.mixin.MineraftMixin\".
     *
     * @param mixinClassName the mixin class name
     * @return the list
     */
    public List<IMixinInfo> getMixinInfosFullName(String mixinClassName){
        return getMixins().stream().filter(i->i.getClassName().equals(mixinClassName)).toList();
    }

    /**
     * Get mixin info name mixin info by the full name such as \"cn.ksmcbrigade.ma.mixin.MineraftMixin\".
     *
     * @param mixinClassName the mixin class name
     * @return the mixin info
     */
    public IMixinInfo getMixinInfoFullName(String mixinClassName){
        return getMixins().stream().filter(i->i.getClassName().equals(mixinClassName)).findAny().orElseThrow();
    }


    /**
     * Print the class node.
     *
     * @param stream the stream
     */
    public void print(OutputStream stream){
        Bytecode.textify(context.getClassNode(), stream);
    }

    /**
     * Print hte class node into System.err.
     */
    public void print(){ //default System.err
        print(System.err);
    }

    /**
     * Print class node's methods only.
     *
     * @param stream the stream
     */
    public void printMethodsOnly(OutputStream stream){
        for (MethodNode method : context.getClassNode().methods) {
            Bytecode.textify(method, stream);
        }
    }

    /**
     * Print class node's methods only into System.err.
     */
    public void printMethodsOnly(){ //default System.err
        printMethodsOnly(System.err);
    }

    private static final int ACCESS_MASK =
            Modifier.PRIVATE | Modifier.PROTECTED | Modifier.FINAL;

    /**
     * Make all public non-final boolean.
     * Please DO NOT use it.
     *
     * @return the boolean
     */
    @ApiStatus.Internal
    @ApiStatus.Experimental
    public boolean makeAllPublicNonFinal() {
        ClassNode cn = context.getClassNode();

        cn.access &= ~ACCESS_MASK;
        cn.access |= Modifier.PUBLIC;

        boolean isInterface = (cn.access & Opcodes.ACC_INTERFACE) != 0;

        for (MethodNode m : cn.methods) {
            if ("<clinit>".equals(m.name)) continue;
            if ("<init>".equals(m.name)) {
                m.access &= ~(Modifier.PRIVATE | Modifier.PROTECTED);
                m.access |= Modifier.PUBLIC;
                continue;
            }
            if ((m.access & (Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE)) != 0) continue;

            m.access &= ~ACCESS_MASK;
            m.access |= Modifier.PUBLIC;
        }

        if (!isInterface) {
            for (FieldNode f : cn.fields) {
                if ((f.access & Opcodes.ACC_SYNTHETIC) != 0) continue;
                f.access &= ~ACCESS_MASK;
                f.access |= Modifier.PUBLIC;
            }
        }
        return true;
    }

    /**
     * The enum Phase.
     */
    public enum Phase{
        /**
         * Pre apply phase.
         */
        PRE_APPLY,
        /**
         * Post apply phase.
         */
        POST_APPLY,
    }
}
