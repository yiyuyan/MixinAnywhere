# MixinAdjusts / MixinAnywhere
## Introduction
This mod added more events around the Mixins and provided the ability to directly access the mixin classes  implemented based on the MixinExtensions, MixinCoprocessor,IClassTracker and MixinService to enhance the Mixin.

### Main Events:
#### tips: Select only one or two from each part
- ExtensionApplyEvent (ExtensionPart)
- ClassGenerateEvent (ClassGeneratorPart)
- LockEvent (ReEntranceLockPart)
- LockDepthEvent (ReEntranceLockPart)
- ClassTrackInvalidClassEvent (IClassTrackerPart)
- MixinAuditTrailEvent (IMixinAuditTrailPart)

### Main Features:
- Runtime modify and remove mixins (from the ExtensionApplyEvent)
- Runtime force export or print classes. (from the ExtensionApplyEvent)
- Runtime set the priority of the mixins. (from the ExtensionApplyEvent)
- MixinAccess (based on the MixinCoprocessor mostly)
- ReloadableMixinClasses (When ma.reloadableMixinClasses.enable=true,based on the LockEvent LockDepthEvent)


## Version Support Status:
### Dependencies
- ASM
- Mixin
- JDK21
### Test Passed Versions:
- Fabric 1.21 ~ 26.4.1
- NeoForge 1.21 ~ 26.4.1
### Dev Version Attributes:
- Minecraft Version: 1.21.9
- Fabric Loader Version: 0.17.3
- NeoForge Version: 21.9.16-beta

