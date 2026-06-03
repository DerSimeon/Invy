-keepnames class lol.simeon.invy.Invy


-keep class kotlin.Metadata { *; }
-keep class xyz.jpenilla.**.* { *; }
-keep class dev.triumphteam.**.* { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-dontshrink
-dontoptimize
-overloadaggressively
-useuniqueclassmembernames
-adaptclassstrings
-dontwarn
-printmapping build/proguard-mapping.txt