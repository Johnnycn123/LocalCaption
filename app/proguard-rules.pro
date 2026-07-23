# Keep the Kotlin-side JNI entry points used by sherpa-onnx.
-keep class com.k2fsa.sherpa.onnx.** { *; }

# Room schemas are handled by generated code; no broad keep rule is needed here.
