#include "scene_graph.hpp"

#include <cmath>
#include <unordered_map>
#include <utility>
#include <vector>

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
        const auto& transform = node.transform;
        if (!std::isfinite(transform.x) || !std::isfinite(transform.y) ||
            !std::isfinite(transform.scale) || !std::isfinite(transform.rotationRadians)) {
            errors.emplace_back("node transform must contain finite values");
        }
        if (transform.scale < kMinScale) {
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

    // Iterative parent-chain traversal avoids recursion on untrusted imported hierarchies.
    enum class Mark : unsigned char { Unvisited, Visiting, Visited };
    std::unordered_map<std::uint64_t, Mark> marks;
    marks.reserve(byId.size());
    for (const auto& entry : byId) {
        marks.emplace(entry.first, Mark::Unvisited);
    }

    bool cycleFound = false;
    std::vector<std::uint64_t> path;
    path.reserve(byId.size());

    for (const auto& entry : byId) {
        const auto startId = entry.first;
        if (marks.at(startId) == Mark::Visited) continue;

        path.clear();
        auto currentId = startId;
        while (currentId != 0) {
            const auto mark = marks.find(currentId);
            if (mark == marks.end()) break; // Missing parent is reported above.
            if (mark->second == Mark::Visiting) {
                cycleFound = true;
                break;
            }
            if (mark->second == Mark::Visited) break;

            mark->second = Mark::Visiting;
            path.push_back(currentId);
            const auto* currentNode = byId.at(currentId);
            currentId = currentNode->parentId;
        }

        for (const auto visitedId : path) {
            marks.at(visitedId) = Mark::Visited;
        }
        if (cycleFound) break;
    }

    if (cycleFound) errors.emplace_back("scene hierarchy contains a cycle");
    return errors;
}

} // namespace vagabond
