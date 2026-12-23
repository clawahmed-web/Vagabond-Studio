#include "particle_system.hpp"

#include <algorithm>
#include <cmath>
#include <numbers>

namespace vagabond {

ParticleSystem::ParticleSystem(ParticleEmitterConfig config)
    : config_(config), randomState_(config.randomSeed == 0 ? 1U : config.randomSeed) {
    if (!std::isfinite(config_.origin.x)) config_.origin.x = 0.0F;
    if (!std::isfinite(config_.origin.y)) config_.origin.y = 0.0F;
    if (!std::isfinite(config_.acceleration.x)) config_.acceleration.x = 0.0F;
    if (!std::isfinite(config_.acceleration.y)) config_.acceleration.y = 0.0F;
    if (!std::isfinite(config_.directionRadians)) config_.directionRadians = 0.0F;
    if (!std::isfinite(config_.emissionRate)) config_.emissionRate = 0.0F;
    if (!std::isfinite(config_.lifetimeMin)) config_.lifetimeMin = 0.5F;
    if (!std::isfinite(config_.lifetimeMax)) config_.lifetimeMax = 2.0F;
    if (!std::isfinite(config_.speedMin)) config_.speedMin = 0.0F;
    if (!std::isfinite(config_.speedMax)) config_.speedMax = 0.0F;
    if (!std::isfinite(config_.spreadRadians)) config_.spreadRadians = 0.0F;
    if (!std::isfinite(config_.particleSize)) config_.particleSize = 1.0F;

    config_.emissionRate = std::clamp(config_.emissionRate, 0.0F, 20'000.0F);
    config_.lifetimeMin = std::clamp(config_.lifetimeMin, 0.02F, 120.0F);
    config_.lifetimeMax = std::clamp(config_.lifetimeMax, config_.lifetimeMin, 120.0F);
    config_.speedMin = std::clamp(config_.speedMin, 0.0F, 100'000.0F);
    config_.speedMax = std::clamp(config_.speedMax, config_.speedMin, 100'000.0F);
    config_.spreadRadians = std::clamp(config_.spreadRadians, 0.0F, 2.0F * std::numbers::pi_v<float>);
    config_.particleSize = std::clamp(config_.particleSize, 0.1F, 512.0F);
    config_.maxParticles = std::clamp<std::size_t>(config_.maxParticles, 1, kHardParticleLimit);
    particles_.reserve(config_.maxParticles);
}

float ParticleSystem::randomUnit() noexcept {
    // xorshift32: deterministic across runs for reproducible scene previews/exports.
    randomState_ ^= randomState_ << 13U;
    randomState_ ^= randomState_ >> 17U;
    randomState_ ^= randomState_ << 5U;
    return static_cast<float>(randomState_) / static_cast<float>(0xFFFFFFFFU);
}

float ParticleSystem::randomRange(float minimum, float maximum) noexcept {
    return minimum + (maximum - minimum) * randomUnit();
}

void ParticleSystem::emitOne() {
    if (particles_.size() >= config_.maxParticles) return;

    const float halfSpread = config_.spreadRadians * 0.5F;
    const float angle = config_.directionRadians + randomRange(-halfSpread, halfSpread);
    const float speed = randomRange(config_.speedMin, config_.speedMax);

    Particle particle;
    particle.position = config_.origin;
    particle.velocity = {std::cos(angle) * speed, std::sin(angle) * speed};
    particle.lifetimeSeconds = randomRange(config_.lifetimeMin, config_.lifetimeMax);
    particle.size = config_.particleSize;
    particles_.push_back(particle);
}

void ParticleSystem::update(float deltaSeconds) {
    if (!std::isfinite(deltaSeconds) || deltaSeconds <= 0.0F) return;
    const float dt = std::min(deltaSeconds, kMaxDeltaSeconds);

    for (auto& particle : particles_) {
        particle.ageSeconds += dt;
        particle.velocity.x += config_.acceleration.x * dt;
        particle.velocity.y += config_.acceleration.y * dt;
        particle.position.x += particle.velocity.x * dt;
        particle.position.y += particle.velocity.y * dt;
        const float lifeProgress = particle.ageSeconds / particle.lifetimeSeconds;
        particle.opacity = std::clamp(1.0F - lifeProgress, 0.0F, 1.0F);
    }

    std::erase_if(particles_, [](const Particle& particle) {
        return particle.ageSeconds >= particle.lifetimeSeconds;
    });

    emissionRemainder_ += config_.emissionRate * dt;
    const auto requested = static_cast<std::size_t>(emissionRemainder_);
    emissionRemainder_ -= static_cast<float>(requested);
    const auto available = config_.maxParticles - particles_.size();
    const auto count = std::min(requested, available);
    for (std::size_t i = 0; i < count; ++i) emitOne();
}

void ParticleSystem::setCapacityLimit(std::size_t maxParticles) noexcept {
    config_.maxParticles = std::clamp<std::size_t>(maxParticles, 1, kHardParticleLimit);
    if (particles_.size() > config_.maxParticles) particles_.resize(config_.maxParticles);
    if (particles_.capacity() < config_.maxParticles) particles_.reserve(config_.maxParticles);
}

void ParticleSystem::clear() noexcept {
    particles_.clear();
    emissionRemainder_ = 0.0F;
}

const std::vector<Particle>& ParticleSystem::particles() const noexcept {
    return particles_;
}

std::size_t ParticleSystem::capacityLimit() const noexcept {
    return config_.maxParticles;
}

} // namespace vagabond
