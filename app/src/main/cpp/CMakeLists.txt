cmake_minimum_required(VERSION 3.4.1)
project("parcialfinal3")

# ✅ Ruta literal al directorio nativo de OpenCV
set(OpenCV_DIR "C:/Users/Devlepa/AndroidStudioProjects/ParcialFinal3/OpenCV-android-sdk/sdk/native/jni")

# ✅ Incluir manualmente las librerías .so precompiladas de OpenCV
add_library(lib_opencv SHARED IMPORTED)
set_target_properties(lib_opencv PROPERTIES IMPORTED_LOCATION
        "${OpenCV_DIR}/../libs/${ANDROID_ABI}/libopencv_java4.so")

# ✅ Tu biblioteca JNI
add_library(native-lib SHARED native-lib.cpp)

find_library(log-lib log)

# ✅ Incluir headers de OpenCV manualmente
include_directories("${OpenCV_DIR}/../include")

# ✅ Enlazar librerías
target_link_libraries(native-lib
        ${log-lib}
        lib_opencv)
