# Lo que se lee por su nombre: las figuras de los ejercicios
-keepclassmembers class **.R$drawable { public static <fields>; }

# Los widgets: la librería, aún alfa, no trae sus reglas. Sin ellas R8 junta las dos clases y dejan de ponerse al día
-keepattributes RuntimeVisibleAnnotations
-keep @interface androidx.glance.wear.AssociateWithGlanceWearWidget { *; }
-keep @androidx.glance.wear.AssociateWithGlanceWearWidget class *
-keep class * extends androidx.glance.wear.GlanceWearWidget { <init>(...); }
