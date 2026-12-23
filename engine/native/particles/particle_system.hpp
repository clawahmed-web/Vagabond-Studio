#pragma once

#include <cstddef>
#include <cstdint>
#include <vector>

namespace vagabond {

struct Vec2 {
    float x{0.0F};
    float y{0.0F};
};

struct Particle {
    Vec2 position{};
    Vec2 velocity{};
    float ageSeconds{0.0F};
    float lifetimeSeconds{1.0F};
    float size{1.0F};
    float opacity{1.0F};
};

struct ParticleEmitterConfig {
    Vec2 origin{};
    float emissionRate{30.0F};
    float lifetimeMin{0.5F};
    float lifetimeMax{2.0F};
    float speedMin{10.0F};
    float speedMax{40.0F};
    float directionRadians{0.0F};
    float spreadRadians{6.2831853F};
    Vec2 acceleration{0.0F, 0.0F};
    float particleSize{2.0F};
    std::size_t maxParticles{2'000};
    std::uint32_t randomSeed{0xA0B0C0D0U};
};

/**
 * Bounded deterministic CPU particle simulation.
 * Rendering and GPU upload are intentionally handled by a separate backend.
 */
class ParticleSystem final {
public:
    static constexpr std::size_t kHardParticleLimit = 100'000;
    static constexpr float kMaxDeltaSeconds = 0.05F;

    explicit ParticleSystem(ParticleEmitterConfig config = {});
    void update(float deltaSeconds);
    void setCapacityLimit(std::size_t maxParticles) noexcept;
    void clear() noexcept;

    [[nodiscard]] const std::vector<Particle>& particles() const noexcept;
    [[nodiscard]] std::size_t capacityLimit() const noexcept;

private:
    [[nodiscard]] float randomUnit() noexcept;
    [[nodiscard]] float randomRange(float minimum, float maximum) noexcept;
    void emitOne();

    ParticleEmitterConfig config_;
    std::vector<Particle> particles_;
    float emissionRemainder_{0.0F};
    std::uint32_t randomState_{0};
};

} // namespace vagabond
