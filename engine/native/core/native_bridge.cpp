#include <jni.h>
#if defined(__ANDROID__)
#define VK_USE_PLATFORM_ANDROID_KHR
#include <vulkan/vulkan.h>
#include <android/native_window.h>
#include <android/native_window_jni.h>
#endif

#include "particles/particle_system.hpp"

#include <algorithm>
#include <cstdint>
#include <cstring>
#include <limits>
#include <memory>
#include <mutex>
#include <unordered_map>
#include <vector>

namespace {
std::mutex gParticleMutex;
std::unordered_map<jlong, std::unique_ptr<vagabond::ParticleSystem>> gParticleSystems;
jlong gNextParticleHandle = 1;

// Keep handles positive and avoid replacing a live entry when the counter wraps.
jlong allocateParticleHandleLocked() noexcept {
    const jlong maximum = std::numeric_limits<jlong>::max();
    for (std::size_t attempt = 0; attempt <= gParticleSystems.size(); ++attempt) {
        const jlong candidate = gNextParticleHandle > 0 ? gNextParticleHandle : 1;
        gNextParticleHandle = candidate == maximum ? 1 : candidate + 1;
        if (gParticleSystems.find(candidate) == gParticleSystems.end()) return candidate;
    }
    return 0;
}
} // namespace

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
    try {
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
        const jlong handle = allocateParticleHandleLocked();
        if (handle == 0) return 0;
        const auto [entry, inserted] = gParticleSystems.emplace(handle, std::move(system));
        return inserted ? entry->first : 0;
    } catch (...) {
        // Never allow a C++ allocation exception to unwind across the JNI ABI.
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_setMaxParticles(
    JNIEnv*, jobject, jlong handle, jint maxParticles) {
    if (handle <= 0) return;
    try {
        std::lock_guard<std::mutex> lock(gParticleMutex);
        const auto found = gParticleSystems.find(handle);
        if (found == gParticleSystems.end()) return;
        found->second->setCapacityLimit(static_cast<std::size_t>(std::clamp(maxParticles, 1, 2'000)));
    } catch (...) {
        // Capacity changes are best-effort and must not unwind across JNI.
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_updateInto(
    JNIEnv* env, jobject, jlong handle, jfloat deltaSeconds, jobject snapshotBuffer) {
    if (handle <= 0 || snapshotBuffer == nullptr) return 0;
    auto* output = static_cast<jfloat*>(env->GetDirectBufferAddress(snapshotBuffer));
    const jlong capacity = env->GetDirectBufferCapacity(snapshotBuffer);
    if (output == nullptr || capacity < 3) return 0;

    try {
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
    } catch (...) {
        // Keep native failures contained at the JNI boundary; the renderer treats
        // a zero count as an empty frame and can continue rendering other layers.
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_destroy(
    JNIEnv*, jobject, jlong handle) {
    if (handle <= 0) return;
    try {
        std::lock_guard<std::mutex> lock(gParticleMutex);
        gParticleSystems.erase(handle);
    } catch (...) {
        // Destruction is best-effort and must never unwind through the JNI ABI.
    }
}


#if defined(__ANDROID__)
namespace {
bool hasVulkanExtension(const std::vector<VkExtensionProperties>& extensions, const char* name) {
    return std::any_of(extensions.begin(), extensions.end(), [name](const VkExtensionProperties& extension) {
        return std::strcmp(extension.extensionName, name) == 0;
    });
}
bool hasDeviceExtension(VkPhysicalDevice device, const char* name) {
    std::uint32_t count = 0;
    if (vkEnumerateDeviceExtensionProperties(device, nullptr, &count, nullptr) != VK_SUCCESS || count == 0) return false;
    std::vector<VkExtensionProperties> extensions(count);
    if (vkEnumerateDeviceExtensionProperties(device, nullptr, &count, extensions.data()) != VK_SUCCESS) return false;
    return hasVulkanExtension(extensions, name);
}
} // namespace

extern "C" JNIEXPORT jlongArray JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_probeVulkanCapabilities(JNIEnv* env, jobject) {
    try {
        // [loaderVersion, surfaceExt, androidSurfaceExt, deviceCount, deviceVersion,
        //  graphicsQueue, swapchainExt, vendorId, deviceId, deviceType, instanceCreated]
        jlong values[11] = {};
        auto enumerateVersion = reinterpret_cast<PFN_vkEnumerateInstanceVersion>(
            vkGetInstanceProcAddr(VK_NULL_HANDLE, "vkEnumerateInstanceVersion"));
        std::uint32_t loaderVersion = VK_API_VERSION_1_0;
        if (enumerateVersion != nullptr && enumerateVersion(&loaderVersion) != VK_SUCCESS) loaderVersion = 0;
        values[0] = static_cast<jlong>(loaderVersion);
        if (loaderVersion != 0) {
            std::uint32_t extensionCount = 0;
            if (vkEnumerateInstanceExtensionProperties(nullptr, &extensionCount, nullptr) == VK_SUCCESS) {
                std::vector<VkExtensionProperties> instanceExtensions(extensionCount);
                if (extensionCount == 0 || vkEnumerateInstanceExtensionProperties(
                        nullptr, &extensionCount, instanceExtensions.data()) == VK_SUCCESS) {
                    values[1] = hasVulkanExtension(instanceExtensions, "VK_KHR_surface") ? 1 : 0;
                    values[2] = hasVulkanExtension(instanceExtensions, "VK_KHR_android_surface") ? 1 : 0;
                    VkApplicationInfo applicationInfo{};
                    applicationInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
                    applicationInfo.pApplicationName = "Vagabond Studio";
                    applicationInfo.applicationVersion = 1;
                    applicationInfo.pEngineName = "Vagabond Engine";
                    applicationInfo.engineVersion = 1;
                    applicationInfo.apiVersion = VK_API_VERSION_1_0;
                    VkInstanceCreateInfo createInfo{};
                    createInfo.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
                    createInfo.pApplicationInfo = &applicationInfo;
                    VkInstance instance = VK_NULL_HANDLE;
                    if (vkCreateInstance(&createInfo, nullptr, &instance) == VK_SUCCESS && instance != VK_NULL_HANDLE) {
                        values[10] = 1;
                        std::uint32_t deviceCount = 0;
                        if (vkEnumeratePhysicalDevices(instance, &deviceCount, nullptr) == VK_SUCCESS && deviceCount > 0) {
                            std::vector<VkPhysicalDevice> devices(deviceCount);
                            if (vkEnumeratePhysicalDevices(instance, &deviceCount, devices.data()) == VK_SUCCESS) {
                                values[3] = static_cast<jlong>(deviceCount);
                                int bestCandidateScore = -1;
                                std::uint32_t bestVersion = 0;
                                for (VkPhysicalDevice device : devices) {
                                    VkPhysicalDeviceProperties properties{};
                                    vkGetPhysicalDeviceProperties(device, &properties);
                                    std::uint32_t queueCount = 0;
                                    vkGetPhysicalDeviceQueueFamilyProperties(device, &queueCount, nullptr);
                                    std::vector<VkQueueFamilyProperties> queues(queueCount);
                                    if (queueCount > 0) vkGetPhysicalDeviceQueueFamilyProperties(device, &queueCount, queues.data());
                                    const bool graphicsQueue = std::any_of(queues.begin(), queues.end(), [](const VkQueueFamilyProperties& queue) {
                                        return queue.queueCount > 0 && (queue.queueFlags & VK_QUEUE_GRAPHICS_BIT) != 0;
                                    });
                                    const bool swapchain = hasDeviceExtension(device, "VK_KHR_swapchain");
                                    const int candidateScore = graphicsQueue && swapchain ? 1 : 0;
                                    if (candidateScore > bestCandidateScore ||
                                        (candidateScore == bestCandidateScore && properties.apiVersion >= bestVersion)) {
                                        bestCandidateScore = candidateScore;
                                        bestVersion = properties.apiVersion;
                                        values[4] = static_cast<jlong>(properties.apiVersion);
                                        values[5] = graphicsQueue ? 1 : 0;
                                        values[6] = swapchain ? 1 : 0;
                                        values[7] = static_cast<jlong>(properties.vendorID);
                                        values[8] = static_cast<jlong>(properties.deviceID);
                                        values[9] = static_cast<jlong>(properties.deviceType);
                                    }
                                }
                            }
                        }
                        vkDestroyInstance(instance, nullptr);
                    }
                }
            }
        }
        jlongArray result = env->NewLongArray(11);
        if (result != nullptr) env->SetLongArrayRegion(result, 0, 11, values);
        return result;
    } catch (...) {
        // Native diagnostics are best-effort and must not unwind across the JNI ABI.
        jlong emptySnapshot[11] = {};
        jlongArray result = env->NewLongArray(11);
        if (result != nullptr) env->SetLongArrayRegion(result, 0, 11, emptySnapshot);
        return result;
    }
}

extern "C" JNIEXPORT jlongArray JNICALL
Java_com_vagabondstudio_app_graphics_NativeParticleBridge_probeVulkanSurface(
    JNIEnv* env, jobject, jobject javaSurface) {
    // 0..18 retain capability data; 19..20 carry selected queue-family indices.
    // -1 means that no queue family of that role was found.
    // [instance, surface, devices, graphics, present, swapchain, supported,
    //  formatCount, modeCount, minImages, maxImages, currentW, currentH,
    //  minW, minH, maxW, maxH, usageFlags, compositeAlphaFlags,
    //  graphicsQueueFamily, presentQueueFamily]
    jlong values[21] = {};
    values[19] = -1;
    values[20] = -1;
    // Bounded, serialized VkSurfaceFormatKHR and VkPresentModeKHR details follow
    // the stable 19-value capability header. The policy layer never guesses these.
    constexpr std::uint32_t kMaxSerializedSurfaceEntries = 256;
    std::vector<VkSurfaceFormatKHR> selectedFormats;
    std::vector<VkPresentModeKHR> selectedPresentModes;
    if (javaSurface == nullptr) {
        jlongArray result = env->NewLongArray(21);
        if (result != nullptr) env->SetLongArrayRegion(result, 0, 21, values);
        return result;
    }

    ANativeWindow* window = ANativeWindow_fromSurface(env, javaSurface);
    if (window == nullptr) {
        jlongArray result = env->NewLongArray(21);
        if (result != nullptr) env->SetLongArrayRegion(result, 0, 21, values);
        return result;
    }

    VkInstance instance = VK_NULL_HANDLE;
    VkSurfaceKHR surface = VK_NULL_HANDLE;
    try {
        const char* enabledExtensions[] = {
            VK_KHR_SURFACE_EXTENSION_NAME,
            VK_KHR_ANDROID_SURFACE_EXTENSION_NAME
        };
        VkApplicationInfo appInfo{};
        appInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
        appInfo.pApplicationName = "Vagabond Studio";
        appInfo.applicationVersion = 1;
        appInfo.pEngineName = "Vagabond Engine";
        appInfo.engineVersion = 1;
        appInfo.apiVersion = VK_API_VERSION_1_0;

        VkInstanceCreateInfo createInfo{};
        createInfo.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
        createInfo.pApplicationInfo = &appInfo;
        createInfo.enabledExtensionCount = 2;
        createInfo.ppEnabledExtensionNames = enabledExtensions;
        if (vkCreateInstance(&createInfo, nullptr, &instance) == VK_SUCCESS &&
            instance != VK_NULL_HANDLE) {
            values[0] = 1;
            auto createAndroidSurface = reinterpret_cast<PFN_vkCreateAndroidSurfaceKHR>(
                vkGetInstanceProcAddr(instance, "vkCreateAndroidSurfaceKHR"));
            if (createAndroidSurface != nullptr) {
                VkAndroidSurfaceCreateInfoKHR androidInfo{};
                androidInfo.sType = VK_STRUCTURE_TYPE_ANDROID_SURFACE_CREATE_INFO_KHR;
                androidInfo.window = window;
                if (createAndroidSurface(instance, &androidInfo, nullptr, &surface) == VK_SUCCESS &&
                    surface != VK_NULL_HANDLE) {
                    values[1] = 1;
                    std::uint32_t deviceCount = 0;
                    if (vkEnumeratePhysicalDevices(instance, &deviceCount, nullptr) == VK_SUCCESS) {
                        values[2] = static_cast<jlong>(deviceCount);
                        std::vector<VkPhysicalDevice> devices(deviceCount);
                        if (deviceCount > 0 &&
                            vkEnumeratePhysicalDevices(instance, &deviceCount, devices.data()) == VK_SUCCESS) {
                            int bestSurfaceScore = -1;
                            for (VkPhysicalDevice device : devices) {
                                const bool hasSwapchain = hasDeviceExtension(device, VK_KHR_SWAPCHAIN_EXTENSION_NAME);
                                std::uint32_t queueCount = 0;
                                vkGetPhysicalDeviceQueueFamilyProperties(device, &queueCount, nullptr);
                                std::vector<VkQueueFamilyProperties> queues(queueCount);
                                if (queueCount > 0) {
                                    vkGetPhysicalDeviceQueueFamilyProperties(device, &queueCount, queues.data());
                                }

                                const std::uint32_t noQueueFamily = std::numeric_limits<std::uint32_t>::max();
                                std::uint32_t graphicsQueueFamily = noQueueFamily;
                                std::uint32_t presentQueueFamily = noQueueFamily;
                                for (std::uint32_t index = 0; index < queueCount; ++index) {
                                    if (queues[index].queueCount == 0) continue;
                                    const bool supportsGraphics =
                                        (queues[index].queueFlags & VK_QUEUE_GRAPHICS_BIT) != 0;
                                    VkBool32 surfacePresent = VK_FALSE;
                                    const bool supportsPresent =
                                        vkGetPhysicalDeviceSurfaceSupportKHR(device, index, surface, &surfacePresent) == VK_SUCCESS &&
                                        surfacePresent == VK_TRUE;
                                    // Prefer one family that can do both jobs; otherwise retain
                                    // the first valid family for each role independently.
                                    if (supportsGraphics && graphicsQueueFamily == noQueueFamily) graphicsQueueFamily = index;
                                    if (supportsPresent && presentQueueFamily == noQueueFamily) presentQueueFamily = index;
                                    if (supportsGraphics && supportsPresent) {
                                        graphicsQueueFamily = index;
                                        presentQueueFamily = index;
                                        break;
                                    }
                                }
                                const bool graphics = graphicsQueueFamily != noQueueFamily;
                                const bool present = presentQueueFamily != noQueueFamily;
                                const bool unifiedQueueFamily = graphics && present &&
                                    graphicsQueueFamily == presentQueueFamily;

                                VkSurfaceCapabilitiesKHR capabilities{};
                                const bool hasSurfaceCapabilities =
                                    vkGetPhysicalDeviceSurfaceCapabilitiesKHR(device, surface, &capabilities) == VK_SUCCESS;
                                std::uint32_t formatCount = 0;
                                const bool formatsQueried =
                                    vkGetPhysicalDeviceSurfaceFormatsKHR(device, surface, &formatCount, nullptr) == VK_SUCCESS;
                                std::uint32_t modeCount = 0;
                                const bool modesQueried =
                                    vkGetPhysicalDeviceSurfacePresentModesKHR(device, surface, &modeCount, nullptr) == VK_SUCCESS;

                                // Fetch the actual surface contracts, not just their counts.
                                // Cap serialized results to keep the JNI payload bounded.
                                std::vector<VkSurfaceFormatKHR> surfaceFormats;
                                if (formatsQueried && formatCount > 0) {
                                    const std::uint32_t requested = std::min(formatCount, kMaxSerializedSurfaceEntries);
                                    surfaceFormats.resize(requested);
                                    std::uint32_t returned = requested;
                                    const VkResult formatResult = vkGetPhysicalDeviceSurfaceFormatsKHR(
                                        device, surface, &returned, surfaceFormats.data());
                                    if (formatResult == VK_SUCCESS || formatResult == VK_INCOMPLETE) {
                                        surfaceFormats.resize(std::min(returned, requested));
                                    } else {
                                        surfaceFormats.clear();
                                    }
                                }
                                std::vector<VkPresentModeKHR> surfacePresentModes;
                                if (modesQueried && modeCount > 0) {
                                    const std::uint32_t requested = std::min(modeCount, kMaxSerializedSurfaceEntries);
                                    surfacePresentModes.resize(requested);
                                    std::uint32_t returned = requested;
                                    const VkResult modeResult = vkGetPhysicalDeviceSurfacePresentModesKHR(
                                        device, surface, &returned, surfacePresentModes.data());
                                    if (modeResult == VK_SUCCESS || modeResult == VK_INCOMPLETE) {
                                        surfacePresentModes.resize(std::min(returned, requested));
                                    } else {
                                        surfacePresentModes.clear();
                                    }
                                }

                                // Score every physical device and retain the strongest complete/partial
                                // presentation candidate. Do not stop at the first swapchain-capable
                                // device: hybrid-GPU systems may expose different queue/surface support.
                                const int score =
                                    (hasSwapchain ? 32 : 0) |
                                    (graphics ? 16 : 0) |
                                    (present ? 8 : 0) |
                                    (hasSurfaceCapabilities ? 4 : 0) |
                                    (!surfaceFormats.empty() ? 2 : 0) |
                                    (!surfacePresentModes.empty() ? 1 : 0) |
                                    (unifiedQueueFamily ? 64 : 0);
                                if (score > bestSurfaceScore) {
                                    bestSurfaceScore = score;
                                    values[3] = graphics ? 1 : 0;
                                    values[4] = present ? 1 : 0;
                                    values[5] = hasSwapchain ? 1 : 0;
                                    values[19] = graphics ? static_cast<jlong>(graphicsQueueFamily) : -1;
                                    values[20] = present ? static_cast<jlong>(presentQueueFamily) : -1;
                                    values[6] = (present && hasSurfaceCapabilities &&
                                                 !surfaceFormats.empty() &&
                                                 !surfacePresentModes.empty()) ? 1 : 0;
                                    values[7] = static_cast<jlong>(surfaceFormats.size());
                                    values[8] = static_cast<jlong>(surfacePresentModes.size());
                                    selectedFormats = surfaceFormats;
                                    selectedPresentModes = surfacePresentModes;
                                    values[9] = hasSurfaceCapabilities ?
                                        static_cast<jlong>(capabilities.minImageCount) : 0;
                                    values[10] = hasSurfaceCapabilities ?
                                        static_cast<jlong>(capabilities.maxImageCount) : 0;
                                    if (hasSurfaceCapabilities) {
                                        const auto variableExtent = std::numeric_limits<std::uint32_t>::max();
                                        values[11] = capabilities.currentExtent.width == variableExtent
                                            ? -1 : static_cast<jlong>(capabilities.currentExtent.width);
                                        values[12] = capabilities.currentExtent.height == variableExtent
                                            ? -1 : static_cast<jlong>(capabilities.currentExtent.height);
                                        values[13] = static_cast<jlong>(capabilities.minImageExtent.width);
                                        values[14] = static_cast<jlong>(capabilities.minImageExtent.height);
                                        values[15] = static_cast<jlong>(capabilities.maxImageExtent.width);
                                        values[16] = static_cast<jlong>(capabilities.maxImageExtent.height);
                                        values[17] = static_cast<jlong>(capabilities.supportedUsageFlags);
                                        values[18] = static_cast<jlong>(capabilities.supportedCompositeAlpha);
                                    }
                                }
                                if (bestSurfaceScore == 127) break;
                            }
                        }
                    }
                }
            }
        }
    } catch (...) {
        // Diagnostics must never unwind through JNI; release any handles acquired so far.
    }
    if (surface != VK_NULL_HANDLE && instance != VK_NULL_HANDLE) vkDestroySurfaceKHR(instance, surface, nullptr);
    if (instance != VK_NULL_HANDLE) vkDestroyInstance(instance, nullptr);
    ANativeWindow_release(window);

    // Snapshot layout: [21 capability/queue values, formatCount, presentModeCount,
    // (format,colorSpace)*, presentMode*]. Counts reflect the bounded payload.
    const jsize formatEntries = static_cast<jsize>(selectedFormats.size());
    const jsize modeEntries = static_cast<jsize>(selectedPresentModes.size());
    const jsize snapshotSize = 23 + formatEntries * 2 + modeEntries;
    jlongArray result = env->NewLongArray(snapshotSize);
    if (result == nullptr) return nullptr;
    env->SetLongArrayRegion(result, 0, 21, values);
    const jlong counts[2] = {formatEntries, modeEntries};
    env->SetLongArrayRegion(result, 21, 2, counts);
    std::vector<jlong> details;
    details.reserve(static_cast<std::size_t>(formatEntries) * 2U + static_cast<std::size_t>(modeEntries));
    for (const auto& format : selectedFormats) {
        details.push_back(static_cast<jlong>(format.format));
        details.push_back(static_cast<jlong>(format.colorSpace));
    }
    for (const auto mode : selectedPresentModes) {
        details.push_back(static_cast<jlong>(mode));
    }
    if (!details.empty()) {
        env->SetLongArrayRegion(result, 23, static_cast<jsize>(details.size()), details.data());
    }
    return result;
}

#endif
