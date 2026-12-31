package cn.ksmcbrigade.ma.events;

import cn.ksmcbrigade.ma.utils.ReflectionUtils;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.struct.SourceMap;
import org.spongepowered.asm.mixin.transformer.ClassInfo;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;
import org.spongepowered.asm.util.Bytecode;

import java.io.OutputStream;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

@SuppressWarnings("unused")
public record ExtensionApplyEvent(Phase phase,ITargetClassContext context) {

    @SuppressWarnings("unchecked")
    public SortedSet<IMixinInfo> getMixins() { //direct field
        return ReflectionUtils.getFieldValue(context,"mixins",SortedSet.class);
    }

    public Set<IMixinInfo> getAppliedMixins() {
        return context.getClassInfo().getAppliedMixins();
    }

    public SourceMap getSourceMap() {
        return  ReflectionUtils.getFieldValue(context,"sourceMap",SourceMap.class);
    }

    public ClassInfo getClassInfo(){
        return context.getClassInfo();
    }

    public String getClassName() {
        return context.getClassInfo().getClassName();
    }

    public String getClassSimpleName() {
        return context.getClassInfo().getSimpleName();
    }

    public boolean hasMixins() {
        return !getMixins().isEmpty();
    }

    public boolean hasMixinsFromMixinConfig(String configFileName) {
        return getMixins().stream().anyMatch((i)->i.getConfig().getName().equals(configFileName));
    }

    public boolean hasMixinTargetInHierarchy(){
        return context.getClassInfo().hasMixinTargetInHierarchy();
    }

    public boolean isMixin(){
        return context.getClassInfo().isMixin();
    }

    public boolean isApplied(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "applied", boolean.class));
    }

    public boolean isExported(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "export", boolean.class));
    }

    public boolean isExportForced(){
        return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(context, "forceExport", boolean.class));
    }

    public boolean setForceExport(boolean forceExport) { //only in POST_APPLY,when the value is true,the class bytes will be exported
        ReflectionUtils.setFieldValue(context, "forceExport", forceExport);
        return isExportForced();
    }

    public boolean removeMixinBinName(String mixinClassSimpleName){ //only in PRE_APPLY, bin name = simple name
        return getMixins().removeIf((i)-> i.getName().equals(mixinClassSimpleName));
    }

    public boolean removeMixinFullName(String mixinClassFullName){ //only in PRE_APPLY
        return getMixins().removeIf((i)-> i.getClassName().equals(mixinClassFullName));
    }

    public List<String> getMixinClassFullNames(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).map(IMixinInfo::getClassName).toList();
    }

    public String getMixinClassFullNameAny(String mixinClassSimpleName){
        return getMixins().stream().filter(i->i.getName().equals(mixinClassSimpleName)).findAny().orElseThrow().getClassName();
    }

    public void print(OutputStream stream){
        Bytecode.textify(context.getClassNode(), stream);
    }

    public void print(){ //default System.err
        print(System.err);
    }

    public void printMethodsOnly(OutputStream stream){
        for (MethodNode method : context.getClassNode().methods) {
            Bytecode.textify(method, stream);
        }
    }

    public void printMethodsOnly(){ //default System.err
        printMethodsOnly(System.err);
    }

    public enum Phase{
        PRE_APPLY,
        POST_APPLY,
    }
}
