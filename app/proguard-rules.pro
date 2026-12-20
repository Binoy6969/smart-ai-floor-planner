# Chettriz Smart AI Floor Planner release rules
# Keep JSON model classes safe if reflection is ever added.
-keep class org.json.** { *; }
# Keep line numbers for readable crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
