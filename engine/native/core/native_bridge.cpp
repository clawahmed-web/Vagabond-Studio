#include <jni.h>

#include "particles/particle_system.hpp"

#include <algorithm>
#include <cstdint>
#include <limits>
#include <memory>
#include <mutex>
#include <unordered_map>
#include <vector>

namespace {
std::mutex gParticleMutex;
std::unordered_map<jlong, std::unique_ptr<vagabond::ParticleSystem>> gParticleSystems;
jlong gNextParticleHandle = 1;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_vagabondstudio_app_MainActivityKt_nativeEngineStatus(JNIEnv* env, jclass) {
    return env->NewStringUTF("Native bridge initialized; particle simulation ready");
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_create(
    JNIEnv*, jobject, jint maxParticles, jfloat emissionRate,
    jfloat lifetimeMin, jfloat lifetimeMax, jfloat speedMin,
    jfloat speedMax, jfloat particleSize, jint randomSeed,
    jfloat directionRadians, jfloat spreadRadians) {
    vagabond::ParticleEmitterConfig config;
    config.maxParticles = static_cast<std::size_t>(std::clamp(maxParticles, 1, 2'000));
    config.emissionRate = emissionRate;
    config.lifetimeMin = lifetimeMin;
    config.lifetimeMax = lifetimeMax;
    config.speedMin = speedMin;
    config.speedMax = speedMax;
    config.particleSize = particleSize;
    config.directionRadians = directionRadians;
    config.spreadRadians = spreadRadians;
    config.randomSeed = static_cast<std::uint32_t>(randomSeed);

    auto system = std::make_unique<vagabond::ParticleSystem>(config);
    std::lock_guard<std::mutex> lock(gParticleMutex);
    const jlong handle = gNextParticleHandle++;
    gParticleSystems.emplace(handle, std::move(system));
    return handle;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_updateInto(
    JNIEnv* env, jobject, jlong handle, jfloat deltaSeconds, jobject snapshotBuffer) {
    if (snapshotBuffer == nullptr) return 0;
    auto* output = static_cast<jfloat*>(env->GetDirectBufferAddress(snapshotBuffer));
    const jlong capacity = env->GetDirectBufferCapacity(snapshotBuffer);
    if (output == nullptr || capacity < 3) return 0;

    std::lock_guard<std::mutex> lock(gParticleMutex);
    const auto found = gParticleSystems.find(handle);
    if (found == gParticleSystems.end()) return 0;

    found->second->update(deltaSeconds);
    const auto& particles = found->second->particles();
    const auto maxCount = static_cast<std::size_t>(capacity / 3);
    const auto count = std::min(particles.size(), maxCount);
    for (std::size_t index = 0; index < count; ++index) {
        const auto offset = index * 3U;
        output[offset] = particles[index].position.x;
        output[offset + 1U] = particles[index].position.y;
        output[offset + 2U] = particles[index].opacity;
    }
    return static_cast<jint>(count);
}

extern "C" JNIEXPORT void JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_destroy(
    JNIEnv*, jobject, jlong handle) {
    std::lock_guard<std::mutex> lock(gParticleMutex);
    gParticleSystems.erase(handle);
}
