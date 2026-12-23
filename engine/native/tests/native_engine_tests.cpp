#include "core/scene_graph.hpp"
#include "particles/particle_system.hpp"

#include <cmath>
#include <cstdint>
#include <iostream>
#include <limits>
#include <numbers>
#include <stdexcept>
#include <string>
#include <vector>

namespace {

void require(bool condition, const std::string& message) {
    if (!condition) throw std::runtime_error(message);
}

bool contains(const std::vector<std::string>& values, const std::string& fragment) {
    for (const auto& value : values) {
        if (value.find(fragment) != std::string::npos) return true;
    }
    return false;
}

void testSceneGraphAcceptsValidHierarchy() {
    vagabond::SceneNode root;
    root.id = 1;
    root.type = vagabond::NodeType::Flower;

    vagabond::SceneNode child;
    child.id = 2;
    child.parentId = 1;
    child.type = vagabond::NodeType::PointCloud;

    const vagabond::SceneGraph scene({root, child});
    require(scene.validate().empty(), "valid scene hierarchy should be accepted");
}

void testSceneGraphRejectsCyclesIteratively() {
    vagabond::SceneNode first;
    first.id = 11;
    first.parentId = 12;

    vagabond::SceneNode second;
    second.id = 12;
    second.parentId = 13;

    vagabond::SceneNode third;
    third.id = 13;
    third.parentId = 11;

    const vagabond::SceneGraph scene({first, second, third});
    require(contains(scene.validate(), "cycle"), "cyclic hierarchy should be rejected");
}

void testSceneGraphRejectsMalformedNodes() {
    vagabond::SceneNode malformed;
    malformed.id = 5;
    malformed.parentId = 999;
    malformed.transform.x = std::numeric_limits<float>::quiet_NaN();
    malformed.transform.scale = -1.0F;
    malformed.opacity = 2.0F;

    const vagabond::SceneGraph scene({malformed});
    const auto errors = scene.validate();
    require(contains(errors, "parent"), "missing parent should be rejected");
    require(contains(errors, "finite"), "non-finite transform should be rejected");
    require(contains(errors, "scale"), "non-positive scale should be rejected");
    require(contains(errors, "opacity"), "invalid opacity should be rejected");
}

void testParticleSystemIsBounded() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 20'000.0F;
    config.lifetimeMin = 2.0F;
    config.lifetimeMax = 2.0F;
    config.maxParticles = 64;
    config.randomSeed = 12345U;

    vagabond::ParticleSystem particles(config);
    particles.update(0.05F);
    require(particles.capacityLimit() == 64, "configured particle limit should be retained");
    require(particles.particles().size() <= 64, "particle count must stay within configured limit");
    require(!particles.particles().empty(), "particle system should emit particles");
}

void testParticleSystemIsDeterministic() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 120.0F;
    config.lifetimeMin = 2.0F;
    config.lifetimeMax = 2.0F;
    config.speedMin = 4.0F;
    config.speedMax = 12.0F;
    config.maxParticles = 128;
    config.randomSeed = 0x12345678U;

    vagabond::ParticleSystem first(config);
    vagabond::ParticleSystem second(config);
    for (int frame = 0; frame < 10; ++frame) {
        first.update(1.0F / 60.0F);
        second.update(1.0F / 60.0F);
    }

    require(first.particles().size() == second.particles().size(),
            "same seed should produce same particle count");
    for (std::size_t index = 0; index < first.particles().size(); ++index) {
        const auto& a = first.particles()[index];
        const auto& b = second.particles()[index];
        require(a.position.x == b.position.x && a.position.y == b.position.y,
                "same seed should produce deterministic particle positions");
        require(a.velocity.x == b.velocity.x && a.velocity.y == b.velocity.y,
                "same seed should produce deterministic particle velocities");
    }
}


void testParticleEmitterHonorsDirectionSpreadAndSpeedRange() {
    vagabond::ParticleEmitterConfig directional;
    directional.emissionRate = 1'000.0F;
    directional.lifetimeMin = 2.0F;
    directional.lifetimeMax = 2.0F;
    directional.speedMin = 5.0F;
    directional.speedMax = 10.0F;
    directional.directionRadians = std::numbers::pi_v<float> / 2.0F;
    directional.spreadRadians = 0.0F;
    directional.maxParticles = 100;

    vagabond::ParticleSystem upward(directional);
    upward.update(0.05F);
    require(!upward.particles().empty(), "directional emitter should produce particles");
    for (const auto& particle : upward.particles()) {
        require(std::abs(particle.velocity.x) < 0.0001F,
                "zero-spread upward emitter should have near-zero horizontal velocity");
        require(particle.velocity.y >= 5.0F && particle.velocity.y <= 10.0F,
                "particle speed should remain within configured range");
    }

    directional.directionRadians = 0.0F;
    directional.speedMin = 4.0F;
    directional.speedMax = 4.0F;
    directional.spreadRadians = std::numbers::pi_v<float> / 3.0F;
    directional.randomSeed = 0xABCDEF01U;
    vagabond::ParticleSystem cone(directional);
    cone.update(0.05F);
    for (const auto& particle : cone.particles()) {
        const float angle = std::atan2(particle.velocity.y, particle.velocity.x);
        require(std::abs(angle) <= std::numbers::pi_v<float> / 6.0F + 0.0001F,
                "particle direction must stay inside configured angular spread");
    }
}

void testParticleSystemIgnoresInvalidDelta() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 60.0F;
    config.maxParticles = 100;
    vagabond::ParticleSystem particles(config);
    particles.update(0.05F);
    const auto count = particles.particles().size();

    particles.update(std::numeric_limits<float>::quiet_NaN());
    particles.update(-1.0F);
    particles.update(std::numeric_limits<float>::infinity());

    require(particles.particles().size() == count,
            "invalid delta times must not mutate particle count");
}

void testParticleSystemClampsHardLimitAndSanitizesConfig() {
    vagabond::ParticleEmitterConfig config;
    config.maxParticles = vagabond::ParticleSystem::kHardParticleLimit + 50;
    config.emissionRate = std::numeric_limits<float>::quiet_NaN();
    config.origin.x = std::numeric_limits<float>::infinity();
    config.particleSize = std::numeric_limits<float>::quiet_NaN();

    vagabond::ParticleSystem particles(config);
    require(particles.capacityLimit() == vagabond::ParticleSystem::kHardParticleLimit,
            "particle capacity must obey the global hard limit");
    particles.update(0.05F);
    require(particles.particles().empty(), "invalid emission rate should be sanitized to zero");
}


void testParticleSystemCanChangeCapacityWithoutResettingExistingParticles() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 1'000.0F;
    config.lifetimeMin = 10.0F;
    config.lifetimeMax = 10.0F;
    config.maxParticles = 8;
    vagabond::ParticleSystem particles(config);
    particles.update(0.05F);
    require(particles.particles().size() == 8, "initial capacity should fill");
    particles.setCapacityLimit(3);
    require(particles.capacityLimit() == 3, "capacity should update to the requested limit");
    require(particles.particles().size() == 3, "lowering capacity should trim excess particles");
    particles.setCapacityLimit(6);
    require(particles.capacityLimit() == 6, "capacity should increase without recreating the emitter");
    particles.update(0.05F);
    require(particles.particles().size() == 6, "emission should resume up to the increased capacity");
}

void testParticleSystemCapsEmissionWithoutBacklog() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 1'000.0F;
    config.lifetimeMin = 10.0F;
    config.lifetimeMax = 10.0F;
    config.maxParticles = 3;

    vagabond::ParticleSystem particles(config);
    particles.update(0.05F);
    require(particles.particles().size() == 3,
            "emission must stop at the configured capacity");
    particles.update(0.05F);
    require(particles.particles().size() == 3,
            "a full emitter must not accumulate an unbounded emission backlog");
}

void testParticleSystemClearResetsEmissionRemainder() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 20.0F;
    config.lifetimeMin = 5.0F;
    config.lifetimeMax = 5.0F;
    config.maxParticles = 10;

    vagabond::ParticleSystem particles(config);
    particles.update(0.025F);
    require(particles.particles().empty(),
            "fractional emission should wait until a complete particle is due");
    particles.clear();
    require(particles.particles().empty(), "clear should remove all active particles");
    particles.update(0.025F);
    require(particles.particles().empty(),
            "clear should also reset fractional emission accumulated before clearing");
    particles.update(0.025F);
    require(particles.particles().size() == 1,
            "a fresh emitter should emit after a complete post-clear interval");
}

void testParticleSystemExpiresParticlesBeforeEmittingReplacement() {
    vagabond::ParticleEmitterConfig config;
    config.emissionRate = 20.0F;
    config.lifetimeMin = 0.05F;
    config.lifetimeMax = 0.05F;
    config.maxParticles = 4;

    vagabond::ParticleSystem particles(config);
    particles.update(0.05F);
    require(particles.particles().size() == 1, "first interval should emit one particle");
    particles.update(0.05F);
    require(particles.particles().size() == 1,
            "expired particles should be removed before replacement emission");
    require(particles.particles().front().ageSeconds < 0.001F,
            "the remaining particle should be the newly emitted replacement");
}

} // namespace

int main() {
    try {
        testSceneGraphAcceptsValidHierarchy();
        testSceneGraphRejectsCyclesIteratively();
        testSceneGraphRejectsMalformedNodes();
        testParticleSystemIsBounded();
        testParticleSystemIsDeterministic();
        testParticleEmitterHonorsDirectionSpreadAndSpeedRange();
        testParticleSystemIgnoresInvalidDelta();
        testParticleSystemClampsHardLimitAndSanitizesConfig();
        testParticleSystemCapsEmissionWithoutBacklog();
        testParticleSystemCanChangeCapacityWithoutResettingExistingParticles();
        testParticleSystemClearResetsEmissionRemainder();
        testParticleSystemExpiresParticlesBeforeEmittingReplacement();
        std::cout << "All native engine tests passed.\n";
        return 0;
    } catch (const std::exception& error) {
        std::cerr << "Native engine test failed: " << error.what() << '\n';
        return 1;
    }
}
