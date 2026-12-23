#pragma once

#include <cstdint>
#include <string>
#include <vector>

namespace vagabond {

enum class NodeType : std::uint8_t {
    ParticleEmitter,
    Flower,
    WaterSurface,
    IceCrystal,
    ImageGlyphField,
    PointCloud
};

struct Transform {
    float x{0.0F};
    float y{0.0F};
    float scale{1.0F};
    float rotationRadians{0.0F};
};

struct SceneNode {
    std::uint64_t id{0};
    NodeType type{NodeType::PointCloud};
    std::uint64_t parentId{0}; // zero means root
    Transform transform{};
    float opacity{1.0F};
    bool visible{true};
};

class SceneGraph final {
public:
    static constexpr std::size_t kMaxNodes = 10'000;
    static constexpr float kMinScale = 0.0001F;

    explicit SceneGraph(std::vector<SceneNode> nodes);
    [[nodiscard]] const std::vector<SceneNode>& nodes() const noexcept;
    [[nodiscard]] std::vector<std::string> validate() const;

private:
    std::vector<SceneNode> nodes_;
};

} // namespace vagabond
