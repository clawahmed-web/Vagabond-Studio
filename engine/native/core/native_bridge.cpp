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
    jfloat speedMax, jfloat particleSize, jint randomSeed) {
    vagabond::ParticleEmitterConfig config;
    config.maxParticles = static_cast<std::size_t>(std::clamp(maxParticles, 1, 2'000));
    config.emissionRate = emissionRate;
    config.lifetimeMin = lifetimeMin;
    config.lifetimeMax = lifetimeMax;
    config.speedMin = speedMin;
    config.speedMax = speedMax;
    config.particleSize = particleSize;
    config.randomSeed = static_cast<std::uint32_t>(randomSeed);

    auto system = std::make_unique<vagabond::ParticleSystem>(config);
    std::lock_guard<std::mutex> lock(gParticleMutex);
    const jlong handle = gNextParticleHandle++;
    gParticleSystems.emplace(handle, std::move(system));
    return handle;
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_update(
    JNIEnv* env, jobject, jlong handle, jfloat deltaSeconds) {
    std::vector<jfloat> snapshot;
    {
        std::lock_guard<std::mutex> lock(gParticleMutex);
        const auto found = gParticleSystems.find(handle);
        if (found == gParticleSystems.end()) return env->NewFloatArray(0);

        found->second->update(deltaSeconds);
        const auto& particles = found->second->particles();
        snapshot.reserve(particles.size() * 4U);
        for (const auto& particle : particles) {
            snapshot.push_back(particle.position.x);
            snapshot.push_back(particle.position.y);
            snapshot.push_back(particle.size);
            snapshot.push_back(particle.opacity);
        }
    }

    if (snapshot.size() > static_cast<std::size_t>(std::numeric_limits<jsize>::max())) {
        return env->NewFloatArray(0);
    }
    const auto length = static_cast<jsize>(snapshot.size());
    jfloatArray result = env->NewFloatArray(length);
    if (result == nullptr || length == 0) return result;
    env->SetFloatArrayRegion(result, 0, length, snapshot.data());
    return result;
}

extern "C" JNIEXPORT void JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_destroy(
    JNIEnv*, jobject, jlong handle) {
    std::lock_guard<std::mutex> lock(gParticleMutex);
    gParticleSystems.erase(handle);
}
