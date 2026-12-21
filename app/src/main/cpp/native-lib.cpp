#include <jni.h>
#include <sys/uio.h>
#include <unistd.h>
#include <cstring>
#include <cstdlib>
#include <cerrno>
#include <android/log.h>

#define LOG_TAG "HajiXiaoNative"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_hajixiao_NativeBridge_readMemory(
        JNIEnv* env, jobject, jint pid, jlong addr, jint size) {
    if (size <= 0 || addr <= 0) return nullptr;
    uint8_t* buf = static_cast<uint8_t*>(malloc(size));
    if (!buf) return nullptr;

    struct iovec local{ buf, static_cast<size_t>(size) };
    struct iovec remote{ reinterpret_cast<void*>(addr), static_cast<size_t>(size) };

    ssize_t n = process_vm_readv(pid, &local, 1, &remote, 1, 0);
    if (n <= 0) {
        LOGE("readv failed: %s", strerror(errno));
        free(buf);
        return nullptr;
    }

    jbyteArray result = env->NewByteArray(static_cast<jsize>(n));
    env->SetByteArrayRegion(result, 0, static_cast<jsize>(n),
                            reinterpret_cast<jbyte*>(buf));
    free(buf);
    return result;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_hajixiao_NativeBridge_writeMemory(
        JNIEnv* env, jobject, jint pid, jlong addr, jbyteArray data) {
    if (!data || addr <= 0) return JNI_FALSE;
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    struct iovec local{ bytes, static_cast<size_t>(size) };
    struct iovec remote{ reinterpret_cast<void*>(addr), static_cast<size_t>(size) };

    ssize_t n = process_vm_writev(pid, &local, 1, &remote, 1, 0);
    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);

    if (n != size) {
        LOGE("writev failed: %s", strerror(errno));
        return JNI_FALSE;
    }
    return JNI_TRUE;
}
