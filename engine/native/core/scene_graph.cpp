#include "scene_graph.hpp"

#include <cmath>
#include <functional>
#include <unordered_map>
#include <unordered_set>
#include <utility>

namespace vagabond {

SceneGraph::SceneGraph(std::vector<SceneNode> nodes) : nodes_(std::move(nodes)) {}

const std::vector<SceneNode>& SceneGraph::nodes() const noexcept {
    return nodes_;
}

std::vector<std::string> SceneGraph::validate() const {
    std::vector<std::string> errors;
    if (nodes_.size() > kMaxNodes) {
        errors.emplace_back("scene exceeds maximum node count");
        return errors;
    }

    std::unordered_map<std::uint64_t, const SceneNode*> byId;
    byId.reserve(nodes_.size());

    for (const auto& node : nodes_) {
        if (node.id == 0) {
            errors.emplace_back("node id must be non-zero");
            continue;
        }
        if (!byId.emplace(node.id, &node).second) {
            errors.emplace_back("node ids must be unique");
        }
        const auto& t = node.transform;
        if (!std::isfinite(t.x) || !std::isfinite(t.y) ||
            !std::isfinite(t.scale) || !std::isfinite(t.rotationRadians)) {
            errors.emplace_back("node transform must contain finite values");
        }
        if (t.scale < kMinScale) {
            errors.emplace_back("node scale must be positive");
        }
        if (!std::isfinite(node.opacity) || node.opacity < 0.0F || node.opacity > 1.0F) {
            errors.emplace_back("node opacity must be between zero and one");
        }
    }

    for (const auto& node : nodes_) {
        if (node.parentId != 0 && byId.find(node.parentId) == byId.end()) {
            errors.emplace_back("node parent does not exist");
        }
    }

    // Three-color DFS detects parent cycles without recursive traversal of scene data.
    enum class Mark : std::uint8_t { Unvisited, Visiting, Visited };
    std::unordered_map<std::uint64_t, Mark> marks;
    marks.reserve(byId.size());
    for (const auto& [id, unused] : byId) {
        (void)unused;
        marks.emplace(id, Mark::Unvisited);
    }

    std::function<bool(std::uint64_t)> visit = [&](std::uint64_t id) {
        auto mark = marks.find(id);
        if (mark == marks.end()) return false;
        if (mark->second == Mark::Visiting) return true;
        if (mark->second == Mark::Visited) return false;

        mark->second = Mark::Visiting;
        const auto* node = byId.at(id);
        if (node->parentId != 0 && byId.contains(node->parentId) && visit(node->parentId)) {
            return true;
        }
        mark->second = Mark::Visited;
        return false;
    };

    bool cycleFound = false;
    for (const auto& [id, unused] : byId) {
        (void)unused;
        if (visit(id)) {
            cycleFound = true;
            break;
        }
    }
    if (cycleFound) errors.emplace_back("scene hierarchy contains a cycle");

    return errors;
}

} // namespace vagabond
