#include <jni.h>
#include <string>
#include <cstdlib>

extern "C" JNIEXPORT void JNICALL
Java_com_example_crashapp_MainActivity_triggerNativeCrash(
        JNIEnv* env,
jobject /* this */) {
int* nullPointer = nullptr;
*nullPointer = 42;  // This will cause a SIGSEGV crash
}