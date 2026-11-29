=== JAR BAUEN ===
Variante A (ohne Installation, empfohlen):
  1. Kostenloses GitHub-Konto, neues Repository erstellen, ALLE Dateien dieses Ordners hochladen
     (auch den versteckten Ordner .github).
  2. Reiter "Actions" -> Workflow "build" laeuft automatisch (ca. 3-5 Min).
  3. Fertigen Lauf anklicken -> unten bei "Artifacts" -> "ghostmode-jar" herunterladen -> ZIP entpacken.
     Darin ist ghostmode-1.0.0.jar (NICHT die -sources.jar).

Variante B (lokal):
  JDK 25 + Gradle 9.5.1 installieren, im Ordner "gradle build" ausfuehren.
  Ergebnis: build/libs/ghostmode-1.0.0.jar

=== INSTALLIEREN ===
.minecraft/mods: ghostmode-1.0.0.jar + Fabric API 0.152.1+26.2 + Mod Menu 20.0.1
Fabric Loader >= 0.19.3, Minecraft 26.2.
