#include <jni.h>
#include <string>

std::string SERVER_URL          = "https://backend.bigtv.gal/rest-api/";
std::string API_KEY             = "552a0a877293fb7";
std::string PURCHASE_CODE       = "a0c11232-66d1-41f3-96b9-85df8f505d87";
std::string ONESIGNAL_APP_ID    = "xxxxxxxxxxxxxxxxxxxxxxxxxxxx";
std::string YOUTUBE_API_KEY     = "xxxxxxxxxxxxxxxxxxxxxxxxxxxx";
std::string TERMS_URL           = "https://bigtv.gal/politica-privacidad/";


//WARNING: ==>> Don't change anything below.
extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getApiServerUrl(
        JNIEnv* env,
        jclass clazz) {
    return env->NewStringUTF(SERVER_URL.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getApiKey(
        JNIEnv* env,
jclass clazz) {
return env->NewStringUTF(API_KEY.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getPurchaseCode(
        JNIEnv* env,
        jclass clazz) {
    return env->NewStringUTF(PURCHASE_CODE.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getOneSignalAppID(
        JNIEnv* env,
        jclass clazz) {
    return env->NewStringUTF(ONESIGNAL_APP_ID.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getYoutubeApiKey(
        JNIEnv* env,
        jclass clazz) {
    return env->NewStringUTF(YOUTUBE_API_KEY.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_code_files_AppConfig_getTermsUrl(
        JNIEnv* env,
        jclass clazz) {
    return env->NewStringUTF(TERMS_URL.c_str());
}