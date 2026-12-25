# Las bibliotecas traen sus propias reglas. Aquí solo va lo de esta app.

# Un cierre en el teléfono tiene que decir en qué línea fue; el nombre del archivo no hace falta
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# El lector de códigos de Google busca estas piezas por su nombre y las crea sin argumentos: sin esto, en la versión de tienda no arranca
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
