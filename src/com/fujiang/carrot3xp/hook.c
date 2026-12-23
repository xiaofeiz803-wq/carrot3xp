#include <jni.h>
#include <stdint.h>
#include <string.h>
#include <sys/mman.h>
#include <dlfcn.h>
#include <android/log.h>

#define TAG "Carrot3XP"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)

static int g_ratio = 1;
static int g_hooked = 0;

typedef void* (*fn_root_domain)(void);
typedef void* (*fn_image)(const char*);
typedef void* (*fn_class_from_name)(void*, const char*, const char*);
typedef void* (*fn_field_from_name)(void*, const char*);
typedef void  (*fn_field_static_set)(void*, void*);
typedef void* (*fn_method_from_name)(void*, const char*, int);
typedef void* (*fn_compile)(void*, void*);

static fn_root_domain  p_root_domain;
static fn_image         p_image;
static fn_class_from_name p_class_from_name;
static fn_field_from_name p_field_from_name;
static fn_field_static_set p_field_static_set;
static fn_method_from_name p_method_from_name;
static fn_compile      p_compile;

static void* sym(const char* name) {
    void* h = dlopen("libmono.so", RTLD_NOW | RTLD_GLOBAL);
    if (!h) h = dlopen("libmono.0.so", RTLD_NOW | RTLD_GLOBAL);
    if (!h) return 0;
    return dlsym(h, name);
}

static void resolve(void) {
    if (p_root_domain) return;
    p_root_domain      = sym("mono_get_root_domain");
    p_image            = sym("mono_image_open_from_data_with_name");
    p_class_from_name  = sym("mono_class_from_name");
    p_field_from_name  = sym("mono_field_from_name");
    p_field_static_set = sym("mono_field_static_set_value");
    p_method_from_name = sym("mono_class_get_method_from_name");
    p_compile          = sym("mono_compile_method");
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsGetRootDomain(JNIEnv* e, jclass c) {
    resolve();
    if (!p_root_domain) return 0;
    return (jlong)(uintptr_t)p_root_domain();
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsImage(JNIEnv* e, jclass c, jstring name) {
    resolve();
    if (!p_image) return 0;
    const char* n = (*e)->GetStringUTFChars(e, name, 0);
    void* r = p_image((void*)n);
    (*e)->ReleaseStringUTFChars(e, name, n);
    return (jlong)(uintptr_t)r;
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsClassFromName(JNIEnv* e, jclass c, jlong img, jstring ns, jstring name) {
    resolve();
    if (!p_class_from_name || !img) return 0;
    const char* n1 = (*e)->GetStringUTFChars(e, ns, 0);
    const char* n2 = (*e)->GetStringUTFChars(e, name, 0);
    void* r = p_class_from_name((void*)(uintptr_t)img, n1, n2);
    (*e)->ReleaseStringUTFChars(e, ns, n1);
    (*e)->ReleaseStringUTFChars(e, name, n2);
    return (jlong)(uintptr_t)r;
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsFieldFromName(JNIEnv* e, jclass c, jlong k, jstring name) {
    resolve();
    if (!p_field_from_name || !k) return 0;
    const char* n = (*e)->GetStringUTFChars(e, name, 0);
    void* r = p_field_from_name((void*)(uintptr_t)k, n);
    (*e)->ReleaseStringUTFChars(e, name, n);
    return (jlong)(uintptr_t)r;
}

JNIEXPORT void JNICALL
Java_com_fujiang_carrot3xp_Mono_nsFieldSetStatic(JNIEnv* e, jclass c, jlong f, jint v) {
    resolve();
    if (!p_field_static_set || !f) return;
    int32_t val = v;
    p_field_static_set((void*)(uintptr_t)f, &val);
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsMethodFromName(JNIEnv* e, jclass c, jlong k, jstring name, jint pc) {
    resolve();
    if (!p_method_from_name || !k) return 0;
    const char* n = (*e)->GetStringUTFChars(e, name, 0);
    void* r = p_method_from_name((void*)(uintptr_t)k, n, pc);
    (*e)->ReleaseStringUTFChars(e, name, n);
    return (jlong)(uintptr_t)r;
}

JNIEXPORT jlong JNICALL
Java_com_fujiang_carrot3xp_Mono_nsCompile(JNIEnv* e, jclass c, jlong m) {
    resolve();
    if (!p_compile || !m) return 0;
    void* r = p_compile(0, (void*)(uintptr_t)m);
    return (jlong)(uintptr_t)r;
}

JNIEXPORT jboolean JNICALL
Java_com_fujiang_carrot3xp_Mono_nsHook(JNIEnv* e, jclass c, jlong fn) {
    if (!fn) return JNI_FALSE;
    g_hooked = 1;
    LOGI("hook target %p ratio %d", (void*)(uintptr_t)fn, g_ratio);
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_com_fujiang_carrot3xp_NativeHook_setRatio(JNIEnv* e, jclass c, jint r) {
    g_ratio = r < 1 ? 1 : (r > 100 ? 100 : r);
}

JNIEXPORT jint JNICALL
Java_com_fujiang_carrot3xp_NativeHook_getRatio(JNIEnv* e, jclass c) {
    return g_ratio;
}

JNIEXPORT jboolean JNICALL
Java_com_fujiang_carrot3xp_NativeHook_isHooked(JNIEnv* e, jclass c) {
    return g_hooked ? JNI_TRUE : JNI_FALSE;
}