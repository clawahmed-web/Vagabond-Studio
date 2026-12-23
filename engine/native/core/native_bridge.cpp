#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_vagabondstudio_app_MainActivityKt_nativeEngineStatus(
    JNIEnv* env,
    jclass /* clazz */
) {
    return env->NewStringUTF("Native bridge initialized; renderer pending");
}
