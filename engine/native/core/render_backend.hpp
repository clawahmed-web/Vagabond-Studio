#pragma once

#include <cstdint>
#include <string>

namespace vagabond {

enum class GraphicsBackend : std::uint8_t {
    Vulkan,
    OpenGLES,
    Unavailable
};

struct BackendCapabilities {
    GraphicsBackend backend{GraphicsBackend::Unavailable};
    std::uint32_t apiMajor{0};
    std::uint32_t apiMinor{0};
    std::uint32_t maxTextureDimension{0};
    bool computeShaders{false};
    bool halfFloatRenderTargets{false};
    std::string deviceLabel;
    std::string driverVersion;
};

struct SurfaceSize {
    std::uint32_t width{0};
    std::uint32_t height{0};
};

/**
 * Backend-neutral lifecycle contract.
 * Concrete Vulkan and OpenGL ES implementations are introduced in later milestones.
 * All methods are intended to be called on the dedicated render thread.
 */
class IRenderBackend {
public:
    virtual ~IRenderBackend() = default;

    virtual bool initialize(std::string& error) = 0;
    virtual bool attachSurface(void* nativeWindow, SurfaceSize size, std::string& error) = 0;
    virtual bool resizeSurface(SurfaceSize size, std::string& error) = 0;
    virtual bool beginFrame(std::string& error) = 0;
    virtual bool submitFrame(std::string& error) = 0;
    virtual void pause() noexcept = 0;
    virtual void releaseSurface() noexcept = 0;
    virtual void shutdown() noexcept = 0;
    [[nodiscard]] virtual BackendCapabilities capabilities() const = 0;
};

} // namespace vagabond
